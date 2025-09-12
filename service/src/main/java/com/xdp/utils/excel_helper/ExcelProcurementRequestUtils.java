package com.xdp.utils.excel_helper;

import com.xdp.dto.ItemDto;
import com.xdp.dto.UnitDto;
import com.xdp.process.ExcelHeader;
import com.xdp.process.ExcelRow;
import com.xdp.service.MdService;
import com.xdp.utils.Constants;
import com.xdp.utils.FieldUtils;
import com.xdp.utils.StyleUtils;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.ss.util.CellRangeAddressList;
import org.apache.poi.xssf.usermodel.*;
import org.springframework.core.io.ClassPathResource;
import java.awt.Color;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;

public class ExcelProcurementRequestUtils {

    private XSSFWorkbook workbook;
    private XSSFSheet sheet;
    private XSSFSheet sheetData;
    private final List<ExcelHeader> excelHeaders;
    private final List<ItemDto> items;
    private final List<UnitDto> units;

    public ExcelProcurementRequestUtils(Long companyId, List<ExcelHeader> excelHeaders, MdService mdService) {
        this.excelHeaders = excelHeaders;
        items = mdService.getAllItems(companyId);
        units = mdService.listUnit(companyId);
    }

    public byte[] processExportData(String path) throws Exception {

        ClassPathResource resource = new ClassPathResource(path);
        InputStream inputStream = resource.getInputStream();

        workbook = new XSSFWorkbook(inputStream);

        sheetData = workbook.createSheet("Data");
        // Đặt mật khẩu bảo vệ sheet
        sheetData.protectSheet("mypassword");
        writeHeaderLineData();

        sheet = workbook.getSheetAt(0);
        // Đặt mật khẩu bảo vệ sheet
        sheet.protectSheet("mypassword");
        Row row = sheet.getRow(3);
        Cell cell = row.getCell(0);
        cell.setCellValue(Constants.getLocalisedText("list-of-goods-and-services"));
        writeHeaderLine();
        createSelectColumn();
//        validateCellIsNumber();
        writeData();

        ByteArrayOutputStream out = new ByteArrayOutputStream();
        workbook.write(out);
        workbook.close();

        return out.toByteArray();
    }

    private void writeHeaderLineData() {
        Row row = sheetData.createRow(0);

        AtomicInteger index = new AtomicInteger();
        FieldUtils.ARRAY.forEach(s -> {
            sheetData.setColumnWidth(index.get(), FieldUtils.ARRAY_WIDTH.get(index.get()));
            Cell cell = row.createCell(index.get());
            cell.setCellValue(Constants.getLocalisedText("procurement-request-" + s));
            index.getAndIncrement();
        });

        AtomicInteger indexData = new AtomicInteger(1);
        items.forEach(itemDto -> {
            Row rowData = sheetData.createRow(indexData.get());
            rowData.createCell(0).setCellValue(itemDto.getCode());
            rowData.createCell(1).setCellValue(itemDto.getName());
            rowData.createCell(2).setCellValue(itemDto.getDescription());
            UnitDto unitDto = units.stream().filter(unitDto1 -> unitDto1.getId().equals(itemDto.getUnitId()))
                    .findFirst().orElse(new UnitDto());
            rowData.createCell(3).setCellValue(unitDto.getUnitName());
            rowData.createCell(4).setCellValue(itemDto.getUnitId());
            indexData.getAndIncrement();
        });

        sheetData.setColumnHidden(4, true);
    }

    private void writeHeaderLine() {
        Row row = sheet.getRow(11);

        AtomicInteger index = new AtomicInteger();
        excelHeaders.forEach(excelHeader -> {
            Map<String, Object> props = excelHeader.getProps();
            sheet.setColumnWidth(index.get(),
                    props.containsKey(StyleUtils.WIDTH) ? (int) props.get(StyleUtils.WIDTH) : 25 * 256);
            CellStyle style = createStyle(excelHeader.getStyle());
            Cell cell = row.createCell(index.get());
            cell.setCellValue(excelHeader.getName());
            cell.setCellStyle(style);
            index.getAndIncrement();
        });
    }

    private void writeData() {
        int size = items.size() + 1;

        CellStyle numberStyle = workbook.createCellStyle();
        DataFormat format = workbook.createDataFormat();
        numberStyle.setDataFormat(format.getFormat("#,##0.00"));
        numberStyle.setLocked(false);  // Mở khóa ô này

        CellStyle numberStyleInt = workbook.createCellStyle();
        DataFormat formatInt = workbook.createDataFormat();
        numberStyleInt.setDataFormat(formatInt.getFormat("#,###"));
        numberStyleInt.setLocked(false);  // Mở khóa ô này

        CellStyle style = workbook.createCellStyle();
        style.setLocked(false);  // Mở khóa ô này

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

        for (int i = 0; i < 500; i++) {
            int indexRow = 13 + i;
            Row row = sheet.createRow(12 + i);
            Cell cellSTT = row.createCell(0);
            cellSTT.setCellFormula("IF(B" + indexRow + "=\"\",\"\",ROW()-12)");
            cellSTT.setCellStyle(styleStt);

            Cell cellCode = row.createCell(1);
            cellCode.setCellStyle(style);

            Cell cellName = row.createCell(2);
            cellName.setCellFormula("IFERROR(IF(LEN(VLOOKUP(B" + indexRow + ",'Data'!$A$2:$B$" + size + ",2,FALSE))=0,\"\",VLOOKUP(B" +
                    indexRow + ",'Data'!$A$2:$B$" + size + ",2,FALSE)),\"\")");
            cellName.setCellStyle(styleLock);

            Cell cellDes = row.createCell(3);
            cellDes.setCellStyle(style);

            Cell cellSpec = row.createCell(4);
            cellSpec.setCellFormula("IFERROR(IF(LEN(VLOOKUP(B" + indexRow + ",'Data'!$A$2:$C$" + size + ",3,FALSE))=0,\"\",VLOOKUP(B" +
                    indexRow + ",'Data'!$A$2:$C$" + size + ",3,FALSE)),\"\")");
            cellSpec.setCellStyle(styleLock);

            Cell cellUnit = row.createCell(5);
            cellUnit.setCellFormula("IFERROR(IF(LEN(VLOOKUP(B" + indexRow + ",'Data'!$A$2:$D$" + size + ",4,FALSE))=0,\"\",VLOOKUP(B" +
                    indexRow + ",'Data'!$A$2:$D$" + size + ",4,FALSE)),\"\")");
            cellUnit.setCellStyle(styleLock);

            Cell cellQuantity = row.createCell(6);
            cellQuantity.setCellStyle(numberStyle);

            Cell cellPrice = row.createCell(7);
            cellPrice.setCellStyle(numberStyleInt);

            Cell cellTotal = row.createCell(8);
            cellTotal.setCellFormula("IF(AND(G" + indexRow + "<>\"\",H" + indexRow + "<>\"\"),ROUND(G" + indexRow + "*H" + indexRow + ",0),\"\")");
            cellTotal.setCellStyle(styleLockNumber);
        }
    }

    private CellStyle createStyle(Map<String, Object> style) {
        CellStyle cellStyle = workbook.createCellStyle();
        XSSFFont font = workbook.createFont();
        font.setFontName("Calibri");  // Set font family
        font.setFontHeightInPoints((short) 12); // Optional: font size
        for (Map.Entry<String, Object> entry : style.entrySet()) {
            if (entry.getKey().equals(StyleUtils.BOLD)){
                font.setBold((Boolean) entry.getValue());
            }
            if (entry.getKey().equals(StyleUtils.BORDER_TOP)){
                cellStyle.setBorderTop((BorderStyle) entry.getValue());
            }
            if (entry.getKey().equals(StyleUtils.BORDER_BOTTOM)){
                cellStyle.setBorderBottom((BorderStyle) entry.getValue());
            }
            if (entry.getKey().equals(StyleUtils.BORDER_LEFT)){
                cellStyle.setBorderLeft((BorderStyle) entry.getValue());
            }
            if (entry.getKey().equals(StyleUtils.BORDER_RIGHT)){
                cellStyle.setBorderRight((BorderStyle) entry.getValue());
            }
            if (entry.getKey().equals(StyleUtils.ALIGNMENT)){
                cellStyle.setAlignment((HorizontalAlignment) entry.getValue());
            }
            if (entry.getKey().equals(StyleUtils.VERTICAL_ALIGNMENT)){
                cellStyle.setVerticalAlignment((VerticalAlignment) entry.getValue());
            }
        }
        cellStyle.setFont(font);
        return cellStyle;
    }

    private void createSelectColumn(){

        int size = items.size();
        // Đặt tên cho vùng dữ liệu (A1:A3)
        Name namedRange = workbook.createName();
        namedRange.setNameName("B");
        namedRange.setRefersToFormula("Data!$A$2:$A$" + size);

        // Tạo DataValidationHelper
        DataValidationHelper helper = sheet.getDataValidationHelper();

        // Sử dụng công thức để tạo dropdown
        DataValidationConstraint constraint = helper.createFormulaListConstraint("B");

        // Áp dụng cho cột B, từ dòng 1 đến 100
        CellRangeAddressList addressList = new CellRangeAddressList(12, 500, 1, 1); // Cột B

        DataValidation validation = helper.createValidation(constraint, addressList);

        // Fix lỗi hiển thị drop-down trong Excel
        if (validation instanceof XSSFDataValidation) {
            validation.setSuppressDropDownArrow(true);
            validation.setShowErrorBox(true);
        }

        sheet.addValidationData(validation);
    }

    private void validateCellIsNumber(){

        // Tạo DataValidationHelper
        DataValidationHelper validationHelper = sheet.getDataValidationHelper();

        // Tạo DataValidationConstraint cho kiểu số nguyên (hoặc dùng DECIMAL nếu muốn cho nhập số thực)
        DataValidationConstraint numberConstraint = validationHelper.createIntegerConstraint(
                DataValidationConstraint.OperatorType.BETWEEN,
                "0",  // Số âm rất lớn
                "1.0E308"    // Số dương rất lớn
        );

        // Phạm vi áp dụng
        CellRangeAddressList addressList = new CellRangeAddressList(12, 512, 6, 7);

        // Tạo validation
        DataValidation validation = validationHelper.createValidation(numberConstraint, addressList);

        // Tùy chọn: hiển thị cảnh báo
        validation.setShowErrorBox(true);

        // Thêm validation vào sheet
        sheet.addValidationData(validation);
    }
}
