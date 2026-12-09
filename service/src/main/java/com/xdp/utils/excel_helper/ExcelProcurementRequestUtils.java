package com.xdp.utils.excel_helper;

import com.xdp.dto.*;
import com.xdp.dto.externalapi.ExternalCurrencyDto;
import com.xdp.dto.fm.AccountDTO;
import com.xdp.md.sdk.dto.UnitDTO;
import com.xdp.process.ExcelHeader;
import com.xdp.service.ItemCatalogV2Service;
import com.xdp.service.MdService;
import com.xdp.utils.Constants;
import com.xdp.utils.FieldUtils;
import com.xdp.utils.StyleUtils;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.ss.util.CellRangeAddress;
import org.apache.poi.ss.util.CellRangeAddressList;
import org.apache.poi.ss.util.CellReference;
import org.apache.poi.xssf.usermodel.*;

import java.awt.Color;
import java.io.ByteArrayOutputStream;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Function;
import java.util.stream.Collectors;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.Instant;

public class ExcelProcurementRequestUtils {

    private XSSFWorkbook workbook;
    private XSSFSheet sheet;
    private XSSFSheet sheetData;
    private final List<ExcelHeader> excelHeaders;
    private final List<ItemScmDto> items;
    private final List<UnitDTO> units;
    private final String optional;
    private final List<AccountDTO> budgets;
    private final List<ExternalCurrencyDto> currencies;
    private final List<EmployeeDto> employees;
    private final Boolean isNotCurrency;
    private Map<String, EmployeeDto> employeeNameMap;
    private final List<OrgDto> orgs;
    private final MdService mdService;
    /** Danh mục hàng MD mới: thông số kỹ thuật = thuộc tính hàng (cùng dãy id với sheet dữ liệu getDataSheet). */
    private final ItemCatalogV2Service itemCatalogV2;

    public ExcelProcurementRequestUtils(Long companyId, List<ExcelHeader> excelHeaders,
                                        MdService mdService, ItemCatalogV2Service itemCatalogV2,
                                        String optional, Boolean isNotCurrency) {
        this.itemCatalogV2 = itemCatalogV2;
        this.excelHeaders = excelHeaders;
        this.optional = optional;
        this.isNotCurrency = isNotCurrency;
        this.mdService = mdService;

        CompletableFuture<List<ItemScmDto>> getItems = getItems(companyId, mdService);
        CompletableFuture<List<UnitDTO>> getUnits = getUnits(companyId, mdService);
        CompletableFuture<List<AccountDTO>> getBudgets = getBudgets(companyId, mdService);
        CompletableFuture<List<ExternalCurrencyDto>> getCurrencies = getCurrencies(companyId, mdService);
        CompletableFuture<List<OrgDto>> getOrgs = getOrgs(companyId, mdService);

        // Chờ tất cả công việc hoàn thành
        CompletableFuture.allOf(
                getItems, getUnits, getBudgets, getCurrencies, getOrgs).join();

        // Lấy kết quả
        items = getItems.join();
        units = getUnits.join();
        budgets = getBudgets.join();
        currencies = getCurrencies.join();
        orgs = getOrgs.join();

        List<String> createByIds = items.stream()
                .map(ItemScmDto::getCreateBy)
                .filter(id -> id != null && !id.isEmpty())
                .distinct()
                .toList();

        // Gọi API mới để lấy danh sách nhân viên theo userMappingId
        CompletableFuture<List<EmployeeDto>> getEmployeeInfo = getByUserMappingIds(companyId, createByIds, mdService);

        employees = getEmployeeInfo.join();

        // Tạo map ID → FullName
        if (employees != null && !employees.isEmpty()) {
            employeeNameMap = employees.stream()
                    .filter(e -> e.getUserMappingId() != null)
                    .collect(Collectors.toMap(
                            EmployeeDto::getUserMappingId,
                            e -> e,
                            (v1, v2) -> v1));
        } else {
            employeeNameMap = new HashMap<>();
        }

    }

    // Bố cục sheet nhập liệu (index 0-based). Import phía FE (RequestItemImport.js) tự dò dòng dữ liệu đầu tiên
    // theo cột STT có công thức, nên đổi các hằng số này không cần sửa FE.
    /** Tiêu đề: gộp 2 dòng TITLE_ROW..TITLE_ROW+1 */
    private static final int TITLE_ROW = 0;
    /** Dòng hướng dẫn */
    private static final int INSTRUCTION_ROW = 2;
    /** Dòng header của bảng nhập liệu */
    private static final int HEADER_ROW = 4;
    /** Dòng dữ liệu đầu tiên / số dòng nhập liệu sẵn */
    private static final int DATA_START_ROW = HEADER_ROW + 1;
    private static final int DATA_ROW_COUNT = 500;
    private static final int DATA_END_ROW = DATA_START_ROW + DATA_ROW_COUNT - 1;
    private static final String MAIN_FONT = "Times New Roman";

    // Cột của sheet nhập liệu (0-based) – phải khớp thứ tự header ở ProcurementRequestService.exportTemplate
    // và cột đọc ở FE (RequestItemImport.js).
    private static final int COL_STT = 0;
    private static final int COL_ITEM_CODE = 1;
    private static final int COL_ITEM_NAME = 2;
    private static final int COL_EXPLAIN = 3;
    private static final int COL_PURCHASE_PURPOSE = 4;
    private static final int COL_ITEM_SPEC = 5;
    private static final int COL_ITEM_UNIT = 6;
    private static final int COL_QUANTITY = 7;
    private static final int COL_PRICE = 8;

    /** Cột "Mã - Tên" (ẩn) ở sheet Data, dùng làm nguồn dropdown của cột Mã HHDV. */
    private static final int DATA_COL_CODE_NAME = 8;

    /** Giá trị dropdown Mục đích mua sắm (thứ tự = giá trị purchasePurpose 1, 2, 3). */
    public static final String[] PURCHASE_PURPOSE_OPTIONS = {"Mua mới", "Dự phòng", "Thay thế"};

    private boolean hasCurrency() {
        return Boolean.FALSE.equals(isNotCurrency);
    }

    private boolean hasBudget() {
        return optional.equalsIgnoreCase(FieldUtils.OPTIONAL_BUDGET);
    }

    private int colCurrency() {
        return COL_PRICE + 1;
    }

    /** Thành tiền trước thuế */
    private int colTotal() {
        return hasCurrency() ? colCurrency() + 1 : COL_PRICE + 1;
    }

    private int colOrg() {
        return colTotal() + 1;
    }

    private int colBudget() {
        return colOrg() + 1;
    }

    private static String colLetter(int col) {
        return CellReference.convertNumToColString(col);
    }

    /**
     * Công thức lấy thông tin hàng từ sheet Data theo ô Mã HHDV: khớp theo cột "Mã - Tên" (giá trị chọn từ dropdown),
     * không khớp thì thử theo mã (trường hợp người dùng dán mã).
     */
    private String lookupItemFormula(String codeRef, String dataCol, int size) {
        String codeNameCol = colLetter(DATA_COL_CODE_NAME);
        String match = "IFERROR(MATCH(" + codeRef + ",'Data'!$" + codeNameCol + "$2:$" + codeNameCol + "$" + size + ",0),"
                + "MATCH(" + codeRef + ",'Data'!$A$2:$A$" + size + ",0))";
        String value = "INDEX('Data'!$" + dataCol + "$2:$" + dataCol + "$" + size + "," + match + ")";
        return "IFERROR(IF(LEN(" + value + ")=0,\"\"," + value + "),\"\")";
    }

    public byte[] processExportData(Long companyId) throws Exception {

        // Tự dựng workbook, không đọc template có sẵn. Sheet nhập liệu phải là sheet đầu tiên (index 0).
        workbook = new XSSFWorkbook();
        sheet = workbook.createSheet("Sheet1");
        buildMainSheetLayout();

        sheetData = workbook.createSheet("Data");
        // Đặt mật khẩu bảo vệ sheet
        sheetData.protectSheet("passwordData");
        writeHeaderLineData(companyId);

        if (isNotCurrency.equals(Boolean.FALSE)) {
            XSSFSheet sheetDataCurrency = workbook.createSheet("DataCurrency");
            // Đặt mật khẩu bảo vệ sheet
            sheetDataCurrency.protectSheet("passwordCurrency");
            writeHeaderLineDataCurrency(sheetDataCurrency);
        }

        if (optional.equalsIgnoreCase(FieldUtils.OPTIONAL_BUDGET)) {
            XSSFSheet sheetDataBudget = workbook.createSheet("DataBudget");
            // Đặt mật khẩu bảo vệ sheet
            sheetDataBudget.protectSheet("passwordBudget");
            writeHeaderLineData(sheetDataBudget);
        }

        XSSFSheet sheetOrg = workbook.createSheet("DataOrg");
        writeHeaderLineDataForOrg(sheetOrg);

        // Đặt mật khẩu bảo vệ sheet
        sheet.protectSheet("password");
        workbook.setActiveSheet(0);
        workbook.setSelectedTab(0);

        String huongDanText = "Hướng dẫn: ";
        String boldText = "chỉ cần chọn/ nhập thông tin của những cột được highlight vàng";
        String normalText = ". Đối với các cột highlight màu xám sẽ được tự động điền hoặc tự động tính theo công thức được thiết lập sẵn.";

        String instructionText = huongDanText + "Người dùng " + boldText + normalText;

        Cell cell1 = sheet.getRow(INSTRUCTION_ROW).getCell(0);

        // Tạo RichTextString
        XSSFRichTextString richText = new XSSFRichTextString(instructionText);

        // Tạo font đỏ đậm cho "Hướng dẫn:"
        XSSFFont redBoldFont = ((XSSFWorkbook) workbook).createFont();
        redBoldFont.setBold(true);
        redBoldFont.setColor(IndexedColors.RED.getIndex());

        // Font đen đậm cho phần cần bold
        XSSFFont blackBoldFont = ((XSSFWorkbook) workbook).createFont();
        blackBoldFont.setBold(true);
        blackBoldFont.setColor(IndexedColors.BLACK.getIndex());

        // Tạo font bình thường cho phần còn lại
        XSSFFont normalFont = ((XSSFWorkbook) workbook).createFont();
        normalFont.setColor(IndexedColors.BLACK.getIndex());

        // Áp dụng font đỏ đậm cho "Hướng dẫn:"
        richText.applyFont(0, huongDanText.length(), redBoldFont);
        String start = huongDanText + "Người dùng ";
        String end = huongDanText + "Người dùng " + boldText;

        // Áp dụng font đen đậm cho phần cần bold
        richText.applyFont(start.length(), end.length(), blackBoldFont);
        // Áp dụng font bình thường cho phần còn lại
        richText.applyFont(huongDanText.length(), start.length(), normalFont);
        richText.applyFont(end.length(), instructionText.length(), normalFont);

        // Set giá trị (style wrap/căn lề đã set trong buildMainSheetLayout)
        cell1.setCellValue(richText);

        writeHeaderLine();
        createSelectColumn();
        createSelectColumnPurchasePurpose();
        createSelectColumnOrg();
        if (isNotCurrency.equals(Boolean.FALSE))
            createSelectColumnCurrency();
        if (optional.equalsIgnoreCase(FieldUtils.OPTIONAL_BUDGET))
            createSelectColumnBudget();

        writeData();


        ByteArrayOutputStream out = new ByteArrayOutputStream();
        workbook.write(out);
        workbook.close();

        return out.toByteArray();
    }

    /**
     * Dựng phần khung của sheet nhập liệu (trước đây lấy từ template/template.xlsx):
     * - A1:I2: tiêu đề "Danh sách hàng hóa dịch vụ" (đỏ, đậm, 26pt, căn giữa)
     * - A3:I3: dòng hướng dẫn (nội dung rich text được set ở processExportData)
     * - Dòng 5: header bảng (nội dung được set ở writeHeaderLine), dữ liệu từ dòng 6
     */
    private void buildMainSheetLayout() {
        sheet.setDefaultRowHeightInPoints(15.5f);

        // Tiêu đề
        XSSFFont titleFont = workbook.createFont();
        titleFont.setFontName(MAIN_FONT);
        titleFont.setFontHeightInPoints((short) 26);
        titleFont.setBold(true);
        titleFont.setColor(IndexedColors.RED.getIndex());

        CellStyle titleStyle = workbook.createCellStyle();
        titleStyle.setFont(titleFont);
        titleStyle.setAlignment(HorizontalAlignment.CENTER);
        titleStyle.setVerticalAlignment(VerticalAlignment.CENTER);

        Row titleRow = sheet.createRow(TITLE_ROW);
        titleRow.setHeightInPoints(20f);
        sheet.createRow(TITLE_ROW + 1).setHeightInPoints(20f);
        Cell titleCell = titleRow.createCell(0);
        titleCell.setCellValue(Constants.getLocalisedText("list-of-goods-and-services"));
        titleCell.setCellStyle(titleStyle);
        sheet.addMergedRegion(new CellRangeAddress(TITLE_ROW, TITLE_ROW + 1, 0, 8));

        // Dòng hướng dẫn
        CellStyle instructionStyle = workbook.createCellStyle();
        instructionStyle.setAlignment(HorizontalAlignment.LEFT);
        instructionStyle.setVerticalAlignment(VerticalAlignment.CENTER);
        instructionStyle.setWrapText(true);

        Row instructionRow = sheet.createRow(INSTRUCTION_ROW);
        instructionRow.setHeightInPoints(20f);
        instructionRow.createCell(0).setCellStyle(instructionStyle);
        sheet.addMergedRegion(new CellRangeAddress(INSTRUCTION_ROW, INSTRUCTION_ROW, 0, 8));

        // Dòng header bảng
        sheet.createRow(HEADER_ROW).setHeightInPoints(32f);
    }

    private void writeHeaderLineData(Long companyId) {
        Row row = sheetData.createRow(0);

        AtomicInteger index = new AtomicInteger();

        // Tạo CellStyle cho header
        CellStyle headerStyle = sheetData.getWorkbook().createCellStyle();
        headerStyle.setFillForegroundColor(IndexedColors.YELLOW.getIndex());
        headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);

        // Viền đen 3 cạnh (top, left, right)
        headerStyle.setBorderTop(BorderStyle.THIN);
        headerStyle.setBorderLeft(BorderStyle.THIN);
        headerStyle.setBorderRight(BorderStyle.THIN);
        headerStyle.setTopBorderColor(IndexedColors.BLACK.getIndex());
        headerStyle.setLeftBorderColor(IndexedColors.BLACK.getIndex());
        headerStyle.setRightBorderColor(IndexedColors.BLACK.getIndex());

        // Căn giữa và font đậm
        headerStyle.setAlignment(HorizontalAlignment.CENTER);
        headerStyle.setVerticalAlignment(VerticalAlignment.CENTER);
        Font headerFont = sheetData.getWorkbook().createFont();
        headerFont.setBold(true);
        headerStyle.setFont(headerFont);

        // Tạo cell header
        FieldUtils.ARRAY.forEach(s -> {
            int colIndex = index.getAndIncrement();
            sheetData.setColumnWidth(colIndex, FieldUtils.ARRAY_WIDTH.get(colIndex));
            Cell cell = row.createCell(colIndex);
            cell.setCellValue(Constants.getLocalisedText("procurement-request-" + s));
            cell.setCellStyle(headerStyle);
        });
        // Tạo style cho cột thông số kĩ thuật
        CellStyle wrapTextStyle = workbook.createCellStyle();
        wrapTextStyle.setWrapText(true);
        wrapTextStyle.setVerticalAlignment(VerticalAlignment.TOP);

        // Thêm AutoFilter cho toàn bộ dòng header
        sheetData.setAutoFilter(new CellRangeAddress(0, 0, 0, index.get() - 1));

        // Thông số kỹ thuật theo thuộc tính hàng của danh mục MD mới (cùng id với sheet dữ liệu /v2/item/list)
        List<ItemDto> detailItem = itemCatalogV2.legacyItems(companyId, 1, true);

        // Tạo Mapping tối ưu cho việc tìm kiếm kết xuất excel
        Map<Long, ItemDto> detailItemMap = detailItem.stream()
                .collect(Collectors.toMap(
                        ItemDto::getId,
                        Function.identity()
                ));

        AtomicInteger indexData = new AtomicInteger(1);


        items.forEach(itemDto -> {
            Row rowData = sheetData.createRow(indexData.get());
            rowData.createCell(0).setCellValue(itemDto.getCode());
            rowData.createCell(1).setCellValue(itemDto.getName());

            // Map từ md lấy item trong ebidding-md-service
            ItemDto matchedItem = detailItemMap.get(itemDto.getId());

            // Lấy Item List kết xuất theo dòng ra excel
            String detailValue = "";
            if (matchedItem != null && matchedItem.getItemDetails() != null) {
                detailValue = matchedItem.getItemDetails().stream()
                        .map(d -> d.getIndicator() + ": " + d.getValue())
                        .collect(Collectors.joining(";\n"));
            }

            Cell detailCell = rowData.createCell(2);
            detailCell.setCellValue(detailValue);
            detailCell.setCellStyle(wrapTextStyle);
            // itemDto.getItemDetails().stream()
            //         .map(ItemDetailDto::getValue)
            //         .collect(Collectors.joining(", ")));
            UnitDTO unitDto = units.stream().filter(unitDto1 -> unitDto1.getId().toString().equals(itemDto.getUnit()))
                    .findFirst().orElse(new UnitDTO());
            rowData.createCell(3).setCellValue(itemDto.getUnit());
            rowData.createCell(4).setCellValue(itemDto.getUnit());

            String createById = itemDto.getCreateBy();
            EmployeeDto emp = (createById != null) ? employeeNameMap.get(createById) : null;
            String fullName = (emp != null) ? emp.getFullName() : "";
            String orgName = (emp != null) ? emp.getOrgName() : "";

            rowData.createCell(5).setCellValue(fullName);
            rowData.createCell(6).setCellValue(orgName);

            Instant createDate = itemDto.getCreateDate(); // kiểu Date, có thể null (MD /v2/item/list không set cho mọi item)
            CellStyle dateStyle = workbook.createCellStyle();
            CreationHelper createHelper = workbook.getCreationHelper();
            dateStyle.setDataFormat(createHelper.createDataFormat().getFormat("dd/MM/yyyy"));

            Cell dateCell = rowData.createCell(7);
            if (createDate != null) {
                dateCell.setCellValue(Date.from(createDate));
            }
            dateCell.setCellStyle(dateStyle);

            // "Mã - Tên": nguồn dropdown cột Mã HHDV ở sheet nhập liệu
            rowData.createCell(DATA_COL_CODE_NAME).setCellValue(
                    Objects.toString(itemDto.getCode(), "") + " - " + Objects.toString(itemDto.getName(), ""));
            indexData.getAndIncrement();
        });

        sheetData.setColumnHidden(4, true);
        sheetData.setColumnHidden(DATA_COL_CODE_NAME, true);
    }

    private void writeHeaderLineData(XSSFSheet sheetDataBudget) {
        Row row = sheetDataBudget.createRow(0);

        // Tạo CellStyle cho header màu vàng
        CellStyle headerStyle = sheetDataBudget.getWorkbook().createCellStyle();
        headerStyle.setFillForegroundColor(IndexedColors.YELLOW.getIndex());
        headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);

        // Viền đen xung quanh (tùy chọn)
        headerStyle.setBorderTop(BorderStyle.THIN);
        headerStyle.setBorderBottom(BorderStyle.THIN);
        headerStyle.setBorderLeft(BorderStyle.THIN);
        headerStyle.setBorderRight(BorderStyle.THIN);
        headerStyle.setTopBorderColor(IndexedColors.BLACK.getIndex());
        headerStyle.setBottomBorderColor(IndexedColors.BLACK.getIndex());
        headerStyle.setLeftBorderColor(IndexedColors.BLACK.getIndex());
        headerStyle.setRightBorderColor(IndexedColors.BLACK.getIndex());

        // Căn giữa và font đậm
        headerStyle.setAlignment(HorizontalAlignment.CENTER);
        headerStyle.setVerticalAlignment(VerticalAlignment.CENTER);
        Font headerFont = sheetDataBudget.getWorkbook().createFont();
        headerFont.setBold(true);
        headerStyle.setFont(headerFont);

        AtomicInteger index = new AtomicInteger();
        FieldUtils.ARRAY_BUDGET.forEach(s -> {
            sheetDataBudget.setColumnWidth(index.get(), FieldUtils.ARRAY_BUDGET_WIDTH.get(index.get()));
            Cell cell = row.createCell(index.get());
            cell.setCellValue(Constants.getLocalisedText("procurement-request-" + s));
            cell.setCellStyle(headerStyle); // Áp dụng style vàng
            index.getAndIncrement();
        });

        AtomicInteger indexData = new AtomicInteger(1);
        budgets.forEach(itemDto -> {
            Row rowData = sheetDataBudget.createRow(indexData.get());
            rowData.createCell(0).setCellValue(
                    itemDto.getCode() + " - " + itemDto.getName());
            rowData.createCell(1).setCellValue(itemDto.getCode());
            rowData.createCell(2).setCellValue(itemDto.getName());
            indexData.getAndIncrement();
        });

        sheetDataBudget.setColumnHidden(1, true);
        sheetDataBudget.setColumnHidden(2, true);
    }

    private void writeHeaderLineDataForOrg(XSSFSheet sheetOrg) {
        Row row = sheetOrg.createRow(0);

        // Tạo CellStyle cho header màu vàng
        CellStyle headerStyle = sheetOrg.getWorkbook().createCellStyle();
        headerStyle.setFillForegroundColor(IndexedColors.YELLOW.getIndex());
        headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);

        // Viền đen xung quanh (tùy chọn)
        headerStyle.setBorderTop(BorderStyle.THIN);
        headerStyle.setBorderBottom(BorderStyle.THIN);
        headerStyle.setBorderLeft(BorderStyle.THIN);
        headerStyle.setBorderRight(BorderStyle.THIN);
        headerStyle.setTopBorderColor(IndexedColors.BLACK.getIndex());
        headerStyle.setBottomBorderColor(IndexedColors.BLACK.getIndex());
        headerStyle.setLeftBorderColor(IndexedColors.BLACK.getIndex());
        headerStyle.setRightBorderColor(IndexedColors.BLACK.getIndex());

        // Căn giữa và font đậm
        headerStyle.setAlignment(HorizontalAlignment.CENTER);
        headerStyle.setVerticalAlignment(VerticalAlignment.CENTER);
        Font headerFont = sheetOrg.getWorkbook().createFont();
        headerFont.setBold(true);
        headerStyle.setFont(headerFont);

        AtomicInteger index = new AtomicInteger();
        FieldUtils.ARRAY_BUDGET.forEach(s -> {
            sheetOrg.setColumnWidth(index.get(), FieldUtils.ARRAY_BUDGET_WIDTH.get(index.get()));
            Cell cell = row.createCell(index.get());
            cell.setCellValue(Constants.getLocalisedText("procurement-request-" + s));
            cell.setCellStyle(headerStyle); // Áp dụng style vàng
            index.getAndIncrement();
        });

        AtomicInteger indexData = new AtomicInteger(1);
        orgs.forEach(itemDto -> {
            Row rowData = sheetOrg.createRow(indexData.get());
            rowData.createCell(0).setCellValue(
                    itemDto.getCode() + " - " + itemDto.getName());
            rowData.createCell(1).setCellValue(itemDto.getCode());
            rowData.createCell(2).setCellValue(itemDto.getName());
            indexData.getAndIncrement();
        });

        sheetOrg.setColumnHidden(1, true);
        sheetOrg.setColumnHidden(2, true);
    }


    private void writeHeaderLineDataCurrency(XSSFSheet sheetDataCurrency) {
        Row row = sheetDataCurrency.createRow(0);

        AtomicInteger index = new AtomicInteger();
        FieldUtils.ARRAY_CURRENCY.forEach(s -> {
            sheetDataCurrency.setColumnWidth(index.get(), FieldUtils.ARRAY_CURRENCY_WIDTH.get(index.get()));
            Cell cell = row.createCell(index.get());
            cell.setCellValue(Constants.getLocalisedText("procurement-request-" + s));
            index.getAndIncrement();
        });

        AtomicInteger indexData = new AtomicInteger(1);
        currencies.forEach(itemDto -> {
            Row rowData = sheetDataCurrency.createRow(indexData.get());
            rowData.createCell(0).setCellValue(
                    itemDto.getCode() + " - " + itemDto.getName());
            rowData.createCell(1).setCellValue(itemDto.getCode());
            rowData.createCell(2).setCellValue(itemDto.getName());
            indexData.getAndIncrement();
        });

        sheetDataCurrency.setColumnHidden(1, true);
        sheetDataCurrency.setColumnHidden(2, true);
    }

    private void writeHeaderLine() {
        Row row = sheet.getRow(HEADER_ROW);
        Drawing<?> drawing = sheet.createDrawingPatriarch();

        AtomicInteger index = new AtomicInteger();
        excelHeaders.forEach(excelHeader -> {
            Map<String, Object> props = excelHeader.getProps();
            sheet.setColumnWidth(index.get(),
                    props.containsKey(StyleUtils.WIDTH) ? (int) props.get(StyleUtils.WIDTH) : 25 * 256);
            CellStyle style = createStyle(excelHeader.getStyle());
            Cell cell = row.createCell(index.get());
            cell.setCellValue(excelHeader.getName());
            cell.setCellStyle(style);
            if (Boolean.TRUE.equals(excelHeader.getStyle().get("hasRedStar"))) {
                setCellValueWithRedStar(cell, excelHeader.getName());
            }

            // Nếu có comment → thêm vào cell
            if (excelHeader.getComment() != null && !excelHeader.getComment().isEmpty()) {
                CreationHelper factory = workbook.getCreationHelper();
                ClientAnchor anchor = factory.createClientAnchor();

                anchor.setCol1(cell.getColumnIndex());
                anchor.setCol2(cell.getColumnIndex());
                anchor.setRow1(row.getRowNum());
                anchor.setRow2(row.getRowNum());

                Comment comment = drawing.createCellComment(anchor);

                RichTextString str = factory.createRichTextString(excelHeader.getComment());
                XSSFFont normalFont = (XSSFFont) workbook.createFont();
                normalFont.setFontName("Calibri");
                normalFont.setFontHeightInPoints((short) 15);
                normalFont.setBold(false);
                str.applyFont(normalFont);

                comment.setString(str);
                comment.setAuthor("System");

                cell.setCellComment(comment);
            }

            index.getAndIncrement();
        });
    }

    private void writeData() {
        int size = items.size() + 1;


        CellStyle numberStyle = workbook.createCellStyle();
        DataFormat format = workbook.createDataFormat();
        numberStyle.setDataFormat(format.getFormat("#,##0.00"));
        numberStyle.setLocked(false);

        CellStyle numberStyleInt = workbook.createCellStyle();
        DataFormat formatInt = workbook.createDataFormat();
        numberStyleInt.setDataFormat(formatInt.getFormat("#,###"));
        numberStyleInt.setLocked(false);

        CellStyle style = workbook.createCellStyle();
        style.setLocked(false);

        CellStyle styleLock = workbook.createCellStyle();
        // Tạo font với màu tùy chỉnh (XSSFColor)
        XSSFFont font = workbook.createFont();
        XSSFColor customColor = new XSSFColor(new Color(128, 128, 128), new DefaultIndexedColorMap());
        font.setColor(customColor);
        styleLock.setFont(font);

        CellStyle styleLockNumber = workbook.createCellStyle();
        styleLockNumber.setFont(font);
        styleLockNumber.setDataFormat(format.getFormat("#,##0.00"));

        CellStyle styleStt = workbook.createCellStyle();
        styleStt.setAlignment(HorizontalAlignment.CENTER);
        styleStt.setVerticalAlignment(VerticalAlignment.CENTER);
        styleStt.setFont(font);

        CellStyle editableCodeStyle = workbook.createCellStyle();
        editableCodeStyle.cloneStyleFrom(style); // Copy tất cả properties
        editableCodeStyle.setLocked(false);

        // Đảm bảo copy đầy đủ các thuộc tính
        if (style.getAlignment() != null) {
            editableCodeStyle.setAlignment(style.getAlignment());
        }
        if (style.getVerticalAlignment() != null) {
            editableCodeStyle.setVerticalAlignment(style.getVerticalAlignment());
        }
        // Copy border styles nếu có
        if (style.getBorderTop() != BorderStyle.NONE) {
            editableCodeStyle.setBorderTop(style.getBorderTop());
            editableCodeStyle.setTopBorderColor(style.getTopBorderColor());
        }
        if (style.getBorderBottom() != BorderStyle.NONE) {
            editableCodeStyle.setBorderBottom(style.getBorderBottom());
            editableCodeStyle.setBottomBorderColor(style.getBottomBorderColor());
        }
        if (style.getBorderLeft() != BorderStyle.NONE) {
            editableCodeStyle.setBorderLeft(style.getBorderLeft());
            editableCodeStyle.setLeftBorderColor(style.getLeftBorderColor());
        }
        if (style.getBorderRight() != BorderStyle.NONE) {
            editableCodeStyle.setBorderRight(style.getBorderRight());
            editableCodeStyle.setRightBorderColor(style.getRightBorderColor());
        }

        String qtyCol = colLetter(COL_QUANTITY);
        String priceCol = colLetter(COL_PRICE);

        for (int i = 0; i < DATA_ROW_COUNT; i++) {
            Row row = sheet.createRow(DATA_START_ROW + i);
            int indexRow = row.getRowNum() + 1; // số dòng hiển thị trong Excel (1-based) dùng cho công thức
            String codeRef = "B" + indexRow;

            Cell cellSTT = row.createCell(COL_STT);
            cellSTT.setCellFormula("IF(" + codeRef + "=\"\",\"\",ROW()-" + DATA_START_ROW + ")");
            cellSTT.setCellStyle(styleStt);

            // Mã HHDV: chọn dạng "Mã - Tên" từ dropdown (hoặc dán mã)
            Cell cellCode = row.createCell(COL_ITEM_CODE);
            cellCode.setCellStyle(editableCodeStyle);

            Cell cellName = row.createCell(COL_ITEM_NAME);
            cellName.setCellFormula(lookupItemFormula(codeRef, "B", size));
            cellName.setCellStyle(styleLock);

            Cell cellDes = row.createCell(COL_EXPLAIN);
            cellDes.setCellStyle(style);

            Cell cellPurpose = row.createCell(COL_PURCHASE_PURPOSE);
            cellPurpose.setCellStyle(style);

            Cell cellSpec = row.createCell(COL_ITEM_SPEC);
            cellSpec.setCellFormula(lookupItemFormula(codeRef, "C", size));
            cellSpec.setCellStyle(styleLock);

            Cell cellUnit = row.createCell(COL_ITEM_UNIT);
            cellUnit.setCellFormula(lookupItemFormula(codeRef, "D", size));
            cellUnit.setCellStyle(styleLock);

            Cell cellQuantity = row.createCell(COL_QUANTITY);
            cellQuantity.setCellStyle(numberStyle);

            Cell cellPrice = row.createCell(COL_PRICE);
            cellPrice.setCellStyle(numberStyleInt);

            if (hasCurrency()) {
                Cell cellCurrency = row.createCell(colCurrency());
                cellCurrency.setCellStyle(style);
            }

            // Thành tiền trước thuế = Số lượng x Đơn giá
            Cell cellTotal = row.createCell(colTotal());
            cellTotal.setCellFormula("IF(AND(" + qtyCol + indexRow + "<>\"\"," + priceCol + indexRow + "<>\"\"),ROUND("
                    + qtyCol + indexRow + "*" + priceCol + indexRow + ",0),\"\")");
            cellTotal.setCellStyle(styleLockNumber);

            // Phòng ban
            Cell cellOrg = row.createCell(colOrg());
            cellOrg.setCellStyle(editableCodeStyle);

            if (hasBudget()) {
                Cell cellBudget = row.createCell(colBudget());
                cellBudget.setCellStyle(style);
            }
        }


    }

    private void setCellValueWithRedStar(Cell cell, String text) {
        XSSFRichTextString richText = new XSSFRichTextString(text + " *");

        XSSFFont blackFont = (XSSFFont) workbook.createFont();
        blackFont.setColor(IndexedColors.BLACK.getIndex());
        blackFont.setFontName("Calibri");
        blackFont.setFontHeightInPoints((short) 12);
        blackFont.setBold(true); // in đậm text chính

        XSSFFont redFont = (XSSFFont) workbook.createFont();
        redFont.setColor(IndexedColors.RED.getIndex());
        redFont.setFontName("Calibri");
        redFont.setFontHeightInPoints((short) 12);
        redFont.setBold(true); // in đậm dấu sao

        // Áp dụng font: text đen * đỏ
        richText.applyFont(0, text.length(), blackFont);
        richText.applyFont(text.length(), text.length() + 2, redFont);

        cell.setCellValue(richText);
    }

    private CellStyle createStyle(Map<String, Object> style) {
        CellStyle cellStyle = workbook.createCellStyle();
        XSSFFont font = workbook.createFont();
        font.setFontName("Calibri"); // Set font family
        font.setFontHeightInPoints((short) 12); // Optional: font size
        for (Map.Entry<String, Object> entry : style.entrySet()) {
            if (entry.getKey().equals(StyleUtils.BOLD)) {
                font.setBold((Boolean) entry.getValue());
            }
            if (entry.getKey().equals(StyleUtils.BORDER_TOP)) {
                cellStyle.setBorderTop((BorderStyle) entry.getValue());
            }
            if (entry.getKey().equals(StyleUtils.BORDER_BOTTOM)) {
                cellStyle.setBorderBottom((BorderStyle) entry.getValue());
            }
            if (entry.getKey().equals(StyleUtils.BORDER_LEFT)) {
                cellStyle.setBorderLeft((BorderStyle) entry.getValue());
            }
            if (entry.getKey().equals(StyleUtils.BORDER_RIGHT)) {
                cellStyle.setBorderRight((BorderStyle) entry.getValue());
            }
            if (entry.getKey().equals(StyleUtils.ALIGNMENT)) {
                cellStyle.setAlignment((HorizontalAlignment) entry.getValue());
            }
            if (entry.getKey().equals(StyleUtils.VERTICAL_ALIGNMENT)) {
                cellStyle.setVerticalAlignment((VerticalAlignment) entry.getValue());
            }
            if (entry.getKey().equals("fillForegroundColor")) {
                cellStyle.setFillForegroundColor((Short) entry.getValue());
                cellStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
            }
        }
        cellStyle.setFont(font);
        return cellStyle;
    }

    /** Tạo vùng tên (named range) trỏ tới cột A của sheet dữ liệu và gắn dropdown cho 1 cột của sheet nhập liệu. */
    private void addListValidation(String rangeName, String refersTo, int col) {
        Name namedRange = workbook.createName();
        namedRange.setNameName(rangeName);
        namedRange.setRefersToFormula(refersTo);

        DataValidationHelper helper = sheet.getDataValidationHelper();
        DataValidationConstraint constraint = helper.createFormulaListConstraint(rangeName);
        addValidation(helper, constraint, col, true);
    }

    private void addValidation(DataValidationHelper helper, DataValidationConstraint constraint, int col,
                               boolean showErrorBox) {
        CellRangeAddressList addressList = new CellRangeAddressList(DATA_START_ROW, DATA_END_ROW, col, col);
        DataValidation validation = helper.createValidation(constraint, addressList);

        // Fix lỗi hiển thị drop-down trong Excel
        if (validation instanceof XSSFDataValidation) {
            validation.setSuppressDropDownArrow(true);
            validation.setShowErrorBox(showErrorBox);
        }

        sheet.addValidationData(validation);
    }

    /** Mã HHDV: dropdown hiển thị "Mã - Tên" (cột ẩn của sheet Data). */
    private void createSelectColumn() {
        int size = items.size() + 1;
        String codeNameCol = colLetter(DATA_COL_CODE_NAME);
        // Không bật error box: vẫn cho phép dán trực tiếp mã HHDV (công thức tra cứu hỗ trợ cả 2 dạng)
        Name namedRange = workbook.createName();
        namedRange.setNameName("ListItem");
        namedRange.setRefersToFormula("Data!$" + codeNameCol + "$2:$" + codeNameCol + "$" + size);
        DataValidationHelper helper = sheet.getDataValidationHelper();
        addValidation(helper, helper.createFormulaListConstraint("ListItem"), COL_ITEM_CODE, false);
    }

    /** Mục đích mua sắm: Mua mới / Dự phòng / Thay thế. */
    private void createSelectColumnPurchasePurpose() {
        DataValidationHelper helper = sheet.getDataValidationHelper();
        addValidation(helper, helper.createExplicitListConstraint(PURCHASE_PURPOSE_OPTIONS), COL_PURCHASE_PURPOSE, true);
    }

    private void createSelectColumnBudget() {
        addListValidation("ListBudget", "DataBudget!$A$2:$A$" + (budgets.size() + 1), colBudget());
    }

    private void createSelectColumnOrg() {
        addListValidation("ListOrg", "DataOrg!$A$2:$A$" + (orgs.size() + 1), colOrg());
    }

    private void createSelectColumnCurrency() {
        addListValidation("ListCurrency", "DataCurrency!$A$2:$A$" + (currencies.size() + 1), colCurrency());
    }

    public LinkedList<AccountDTO> getLeafNodes(List<AccountDTO> nodeList) {
        LinkedList<AccountDTO> leafNodes = new LinkedList<>();
        if (nodeList == null || nodeList.isEmpty()) return leafNodes;
        // Gốc = không có cha, hoặc cha không nằm trong danh sách (API lọc tag "fund" có thể chỉ trả khoản mục con) —
        // trước đây bỏ mất các nhánh này ⇒ cột khoản mục ngân sách trống.
        Set<String> codes = nodeList.stream().map(AccountDTO::getCode).filter(Objects::nonNull).collect(Collectors.toSet());
        List<AccountDTO> nodeListParentNull = nodeList.stream()
                .filter(item -> item.getParentCode() == null || item.getParentCode().isEmpty()
                        || !codes.contains(item.getParentCode()))
                .toList();
        for (AccountDTO node : nodeListParentNull) {
            collectLeafNodes(node, leafNodes, nodeList);
        }
        return leafNodes;
    }

    private void collectLeafNodes(AccountDTO node, LinkedList<AccountDTO> leafNodes, List<AccountDTO> nodeList) {
        List<AccountDTO> hasChildren = nodeList.stream()
                .filter(item -> item.getParentCode() != null && item.getParentCode().equals(node.getCode()))
                .toList();
        if (hasChildren.isEmpty()) {
            leafNodes.add(node);
        } else {
            for (AccountDTO child : hasChildren) {
                collectLeafNodes(child, leafNodes, nodeList);
            }
        }
    }

    public CompletableFuture<List<ItemScmDto>> getItems(Long cid, MdService mdService) {
        return CompletableFuture.completedFuture(mdService.getDataSheet(cid));
    }

    public CompletableFuture<List<UnitDTO>> getUnits(Long cid, MdService mdService) {
        List<UnitDTO> unitDTOS = mdService.listUnitMDM(cid)
                .stream().filter(unitDTO -> !unitDTO.getType().equals("currency"))
                .toList();
        return CompletableFuture.completedFuture(unitDTOS);
    }

    public CompletableFuture<List<AccountDTO>> getBudgets(Long cid, MdService mdService) {
        return CompletableFuture.completedFuture(getLeafNodes(mdService.listBudget(cid)));
    }

    public CompletableFuture<List<OrgDto>> getOrgs(Long cid, MdService mdService) {
        return CompletableFuture.completedFuture(mdService.getOrgList(cid));
    }


    public CompletableFuture<List<ExternalCurrencyDto>> getCurrencies(Long cid, MdService mdService) {
        return CompletableFuture.completedFuture(mdService.getAllCurrencyMDM(cid));
    }

    public CompletableFuture<List<EmployeeDto>> getByUserMappingIds(Long companyId, List<String> userIds,
                                                                    MdService mdService) {
        // Gọi trực tiếp hàm trong service để lấy danh sách nhân viên theo
        // userMappingIds
        List<EmployeeDto> employees = mdService.getByUserMappingIds(companyId, userIds);
        if (employees != null && !employees.isEmpty()) {
            for (EmployeeDto emp : employees) {
                System.out.println("Employee => ID: " + emp.getId() + ", FullName: " + emp.getFullName());
            }
        } else {
            System.out.println("No employees found for companyId = " + companyId + " with userIds = " + userIds);
        }

        return CompletableFuture.completedFuture(employees);
    }

}
