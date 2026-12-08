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
            indexData.getAndIncrement();
        });

        sheetData.setColumnHidden(4, true);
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

        for (int i = 0; i < DATA_ROW_COUNT; i++) {
            Row row = sheet.createRow(DATA_START_ROW + i);
            int indexRow = row.getRowNum() + 1; // số dòng hiển thị trong Excel (1-based) dùng cho công thức
            Cell cellSTT = row.createCell(0);
            cellSTT.setCellFormula("IF(B" + indexRow + "=\"\",\"\",ROW()-" + DATA_START_ROW + ")");
            cellSTT.setCellStyle(styleStt);

            Cell cellCode = row.createCell(1);
            cellCode.setCellStyle(editableCodeStyle);

            Cell cellName = row.createCell(2);
            cellName.setCellFormula(
                    "IFERROR(IF(LEN(VLOOKUP(B" + indexRow + ",'Data'!$A$2:$B$" + size + ",2,FALSE))=0,\"\",VLOOKUP(B" +
                            indexRow + ",'Data'!$A$2:$B$" + size + ",2,FALSE)),\"\")");
            cellName.setCellStyle(styleLock);

            Cell cellDes = row.createCell(3);
            cellDes.setCellStyle(style);

            Cell cellSpec = row.createCell(4);
            cellSpec.setCellFormula(
                    "IFERROR(IF(LEN(VLOOKUP(B" + indexRow + ",'Data'!$A$2:$C$" + size + ",3,FALSE))=0,\"\",VLOOKUP(B" +
                            indexRow + ",'Data'!$A$2:$C$" + size + ",3,FALSE)),\"\")");
            cellSpec.setCellStyle(styleLock);

            Cell cellUnit = row.createCell(5);
            cellUnit.setCellFormula(
                    "IFERROR(IF(LEN(VLOOKUP(B" + indexRow + ",'Data'!$A$2:$D$" + size + ",4,FALSE))=0,\"\",VLOOKUP(B" +
                            indexRow + ",'Data'!$A$2:$D$" + size + ",4,FALSE)),\"\")");
            cellUnit.setCellStyle(styleLock);

            Cell cellQuantity = row.createCell(6);
            cellQuantity.setCellStyle(numberStyle);

            Cell cellPrice = row.createCell(7);
            cellPrice.setCellStyle(numberStyleInt);

            int indexCol = 8;
            if (isNotCurrency.equals(Boolean.FALSE)) {
                Cell cellCurrency = row.createCell(indexCol);
                cellCurrency.setCellStyle(style);
                indexCol++;
            }

            Cell cellTax = row.createCell(indexCol);
            cellTax.setCellStyle(numberStyle);
            indexCol++;

            Cell cellTotal = row.createCell(indexCol);
            cellTotal.setCellFormula("IF(AND(G" + indexRow + "<>\"\",H" + indexRow + "<>\"\"),ROUND(G" + indexRow + "*H"
                    + indexRow + ",0),\"\")");
            cellTotal.setCellStyle(styleLockNumber);
            indexCol++;

            String nameCol = "J";
            if (isNotCurrency.equals(Boolean.TRUE)) {
                nameCol = "I";
            }

            Cell cellTotalAfterTax = row.createCell(indexCol);
            cellTotalAfterTax.setCellFormula(
                    "IF(AND(G" + indexRow + "<>\"\",H" + indexRow + "<>\"\"),ROUND(G" + indexRow + "*H" + indexRow
                            + "+(G" + indexRow + "*H" + indexRow + ")*" + nameCol + indexRow + "/100,0),\"\")");
            cellTotalAfterTax.setCellStyle(styleLockNumber);
            indexCol++;

            // style cho cột phòng ban
            Cell cellOrg = row.createCell(indexCol);
            cellOrg.setCellStyle(editableCodeStyle);

            if (optional.equalsIgnoreCase(FieldUtils.OPTIONAL_BUDGET)) {
                Cell cellBudget = row.createCell(indexCol+1);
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

    private void createSelectColumn() {

        int size = items.size() + 1;
        // Đặt tên cho vùng dữ liệu (A1:A3)
        Name namedRange = workbook.createName();
        namedRange.setNameName("B");
        namedRange.setRefersToFormula("Data!$A$2:$A$" + size);

        // Tạo DataValidationHelper
        DataValidationHelper helper = sheet.getDataValidationHelper();

        // Sử dụng công thức để tạo dropdown
        DataValidationConstraint constraint = helper.createFormulaListConstraint("B");

        // Áp dụng cho cột B, từ dòng 1 đến 100
        CellRangeAddressList addressList = new CellRangeAddressList(DATA_START_ROW, DATA_END_ROW, 1, 1); // Cột B

        DataValidation validation = helper.createValidation(constraint, addressList);

        // Fix lỗi hiển thị drop-down trong Excel
        if (validation instanceof XSSFDataValidation) {
            validation.setSuppressDropDownArrow(true);
            validation.setShowErrorBox(true);
        }

        sheet.addValidationData(validation);
    }

    private void createSelectColumnBudget() {

        String nameName = "N";
        int col = 13;
        if (isNotCurrency.equals(Boolean.TRUE)) {
            nameName = "M";
            col = 12;
        }

        int size = budgets.size() + 1;
        // Đặt tên cho vùng dữ liệu (A1:A3)
        Name namedRange = workbook.createName();
        namedRange.setNameName(nameName);
        namedRange.setRefersToFormula("DataBudget!$A$2:$A$" + size);

        // Tạo DataValidationHelper
        DataValidationHelper helper = sheet.getDataValidationHelper();

        // Sử dụng công thức để tạo dropdown
        DataValidationConstraint constraint = helper.createFormulaListConstraint(nameName);

        // Áp dụng cho cột B, từ dòng 1 đến 100
        CellRangeAddressList addressList = new CellRangeAddressList(DATA_START_ROW, DATA_END_ROW, col, col); // Cột M

        DataValidation validation = helper.createValidation(constraint, addressList);

        // Fix lỗi hiển thị drop-down trong Excel
        if (validation instanceof XSSFDataValidation) {
            validation.setSuppressDropDownArrow(true);
            validation.setShowErrorBox(true);
        }

        sheet.addValidationData(validation);
    }

    private void createSelectColumnOrg() {

        String nameName = "L";
        int col = 11;
        int size = orgs.size() + 1;
        // Đặt tên cho vùng dữ liệu (A1:A3)
        Name namedRange = workbook.createName();
        namedRange.setNameName(nameName);
        namedRange.setRefersToFormula("DataOrg!$A$2:$A$" + size);

        // Tạo DataValidationHelper
        DataValidationHelper helper = sheet.getDataValidationHelper();

        // Sử dụng công thức để tạo dropdown
        DataValidationConstraint constraint = helper.createFormulaListConstraint(nameName);

        // Áp dụng cho cột B, từ dòng 1 đến 100
        CellRangeAddressList addressList = new CellRangeAddressList(DATA_START_ROW, DATA_END_ROW, col, col); // Cột M

        DataValidation validation = helper.createValidation(constraint, addressList);

        // Fix lỗi hiển thị drop-down trong Excel
        if (validation instanceof XSSFDataValidation) {
            validation.setSuppressDropDownArrow(true);
            validation.setShowErrorBox(true);
        }

        sheet.addValidationData(validation);
    }

    private void createSelectColumnCurrency() {

        int size = currencies.size() + 1;
        // Đặt tên cho vùng dữ liệu (A1:A3)
        Name namedRange = workbook.createName();
        namedRange.setNameName("I");
        namedRange.setRefersToFormula("DataCurrency!$A$2:$A$" + size);

        // Tạo DataValidationHelper
        DataValidationHelper helper = sheet.getDataValidationHelper();

        // Sử dụng công thức để tạo dropdown
        DataValidationConstraint constraint = helper.createFormulaListConstraint("I");

        // Áp dụng cho cột B, từ dòng 1 đến 100
        CellRangeAddressList addressList = new CellRangeAddressList(DATA_START_ROW, DATA_END_ROW, 8, 8); // Cột I

        DataValidation validation = helper.createValidation(constraint, addressList);

        // Fix lỗi hiển thị drop-down trong Excel
        if (validation instanceof XSSFDataValidation) {
            validation.setSuppressDropDownArrow(true);
            validation.setShowErrorBox(true);
        }

        sheet.addValidationData(validation);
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
