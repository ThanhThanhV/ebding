package com.xdp.utils.excel_helper;

import com.aspose.cells.PageOrientationType;
import com.aspose.cells.PaperSizeType;
import com.aspose.cells.SaveFormat;
import com.xdp.document.utils.Constants;
import com.xdp.lib.exceptions.BusinessException;
import com.xdp.lib.utils.MessageContext;
import com.xdp.process.ExcelHeader;
import com.xdp.process.ExcelReportProcessor;
import com.xdp.process.ExcelRow;
import com.xdp.process.ExcelSheet;
import com.xdp.utils.excel_helper.dto.ExcelHeaderChildDTO;
import com.xdp.utils.excel_helper.dto.ExcelHeaderDTO;
import org.apache.commons.lang3.StringUtils;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.multipart.MultipartFile;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.util.*;

//import static com.vladmihalcea.hibernate.util.LogUtils.LOGGER;
import org.slf4j.Logger;
public class ExcelUtils {

    public static final String FILE_PDF = "pdf";
    public static final String FILE_EXCEL = "excel";
    private static final Logger LOGGER = org.slf4j.LoggerFactory.getLogger(ExcelUtils.class);

    public static ResponseEntity<?> processExportData(MultipartFile file, Map<String, Object> listDataFieldsTemplate,
                                                      List<ExcelHeader> excelHeaders, List<ExcelRow> excelRows,
                                                      String type) throws Exception {
        InputStream inputStream = null;
        if (file != null && !file.isEmpty()) {
            try {
                inputStream = file.getInputStream();
            } catch (Exception e) {
                LOGGER.error(e.getMessage());
            }
        }

        if (inputStream != null) {
            Workbook workbook = new XSSFWorkbook(inputStream);
            Sheet sheet = workbook.getSheetAt(0);
            for (Row row : sheet) {
                for (Cell cell : row) {
                    if (cell.getCellType() == CellType.STRING) {
                        String cellValue = cell.getStringCellValue();
                        for (Map.Entry<String, Object> entry : listDataFieldsTemplate.entrySet()) {
                            String placeholder = "${" + entry.getKey() + "}";
                            if (cellValue.contains(placeholder)) {
                                cellValue = cellValue.replace(placeholder, entry.getValue().toString());
                            }
                        }
                        cell.setCellValue(cellValue);
                    }
                }
            }

            // Ghi workbook đã cập nhật vào một ByteArrayOutputStream
            ByteArrayOutputStream updatedInputStream = new ByteArrayOutputStream();
            workbook.write(updatedInputStream);
            workbook.close();
            inputStream.close();

            // Đổi inputStream thành updatedInputStream
            inputStream = new ByteArrayInputStream(updatedInputStream.toByteArray());
        }

        // Tao format List ExcelSheet
        ExcelSheet excelSheet = new ExcelSheet();

        // Ten trung voi ten Sheet trong template hoac de trong
        excelSheet.setName("Sheet1");
        excelSheet.setCode("Sheet1");

        // Tao Style cho Sheet, cau hinh In
        Map<String, Object> styleExcelSheet = new HashMap<>();
        Map<String, Object> paperSetup = new HashMap<>();
        paperSetup.put("orientation", PageOrientationType.LANDSCAPE);
        paperSetup.put("paperSize", PaperSizeType.PAPER_A_4);
        styleExcelSheet.put("paperSetup", paperSetup);

        excelSheet.setStyle(styleExcelSheet);
        excelSheet.setHeaders(excelHeaders);
        excelSheet.setBody(excelRows);

        List<ExcelSheet> excelSheets = List.of(excelSheet);

        // Goi ham xu ly export
        ExcelReportProcessor processor = new ExcelReportProcessor();
        ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_OCTET_STREAM);

        switch (type) {
            case FILE_PDF:
                processor.createTemplateToPdf(inputStream, excelSheets, byteArrayOutputStream);
                headers.setContentDispositionFormData("attachment", "data-export.pdf");
                break;
            case FILE_EXCEL:
                processor.createTemplate(inputStream, excelSheets, byteArrayOutputStream, SaveFormat.XLSX);
                headers.setContentDispositionFormData("attachment", "data-export.xlsx");
                break;
            default:
                throw new BusinessException("Type note found");
        }

        return new ResponseEntity<>(byteArrayOutputStream.toByteArray(), headers, HttpStatus.OK);
    }

    public static ResponseEntity<?> processExportData(InputStream inputStream, Map<String, Object> listDataFieldsTemplate,
                                                      List<ExcelHeader> excelHeaders, List<ExcelRow> excelRows,
                                                      String type) throws Exception {

        if (inputStream != null) {
            Workbook workbook = new XSSFWorkbook(inputStream);
            Sheet sheet = workbook.getSheetAt(0);
            for (Row row : sheet) {
                for (Cell cell : row) {
                    if (cell.getCellType() == CellType.STRING) {
                        String cellValue = cell.getStringCellValue();
                        for (Map.Entry<String, Object> entry : listDataFieldsTemplate.entrySet()) {
                            String placeholder = "${" + entry.getKey() + "}";
                            if (cellValue.contains(placeholder)) {
                                cellValue = cellValue.replace(placeholder, entry.getValue().toString());
                            }
                        }
                        cell.setCellValue(cellValue);
                    }
                }
            }

            // Ghi workbook đã cập nhật vào một ByteArrayOutputStream
            ByteArrayOutputStream updatedInputStream = new ByteArrayOutputStream();
            workbook.write(updatedInputStream);
            workbook.close();
            inputStream.close();

            // Đổi inputStream thành updatedInputStream
            inputStream = new ByteArrayInputStream(updatedInputStream.toByteArray());
        }

        // Tao format List ExcelSheet
        ExcelSheet excelSheet = new ExcelSheet();

        // Ten trung voi ten Sheet trong template hoac de trong
        excelSheet.setName("Sheet1");
        excelSheet.setCode("Sheet1");

        // Tao Style cho Sheet, cau hinh In
        Map<String, Object> styleExcelSheet = new HashMap<>();
        Map<String, Object> paperSetup = new HashMap<>();
        paperSetup.put("orientation", PageOrientationType.LANDSCAPE);
        paperSetup.put("paperSize", PaperSizeType.PAPER_A_4);
        styleExcelSheet.put("paperSetup", paperSetup);

        excelSheet.setStyle(styleExcelSheet);
        excelSheet.setHeaders(excelHeaders);
        excelSheet.setBody(excelRows);

        List<ExcelSheet> excelSheets = List.of(excelSheet);

        // Goi ham xu ly export
        ExcelReportProcessor processor = new ExcelReportProcessor();
        ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_OCTET_STREAM);

        switch (type) {
            case FILE_PDF:
                processor.createTemplateToPdf(inputStream, excelSheets, byteArrayOutputStream);
                headers.setContentDispositionFormData("attachment", "data-export.pdf");
                break;
            case FILE_EXCEL:
                processor.createTemplate(inputStream, excelSheets, byteArrayOutputStream, SaveFormat.XLSX);
                headers.setContentDispositionFormData("attachment", "data-export.xlsx");
                break;
            default:
                throw new BusinessException("Type note found");
        }

        return new ResponseEntity<>(byteArrayOutputStream.toByteArray(), headers, HttpStatus.OK);
    }

    public static List<ExcelHeader> convertToHeaders(Map<String, ExcelHeaderDTO> renderHeaderExcel) {
        List<ExcelHeader> listHeader = new LinkedList<>();

        for (Map.Entry<String, ExcelHeaderDTO> entry : renderHeaderExcel.entrySet()) {
            String key = entry.getKey();
            ExcelHeaderDTO dto = entry.getValue();
            String locate = MessageContext.getMessage(dto.getLocate());

            // Xu ly style cua thang Header cha
            Map<String, Object> styleAlign = new LinkedHashMap<>();
            processStyleAlign(dto.getStyleAlign(), styleAlign, key);

            // Xu ly du lieu Header con
            List<ExcelHeader> children = new ArrayList<>();
            if (dto.getChildren() != null) {
                for (ExcelHeaderChildDTO childDTO : dto.getChildren()) {
                    String childKey = childDTO.getKey();
                    String childLocate = MessageContext.getMessage(childDTO.getLocate());

                    // Xu ly style cua thang Header con
                    Map<String, Object> childStyleAlign = new LinkedHashMap<>();
                    processStyleAlign(childDTO.getStyleAlign(), childStyleAlign, childKey);

                    children.add(new ExcelHeader(childKey, childLocate, childStyleAlign, childDTO.getTypeValue()));
                }
            }

            ExcelHeader header = new ExcelHeader(key, locate, styleAlign, dto.getTypeValue());
            header.setChildren(children);
            listHeader.add(header);
        }

        return listHeader;
    }

    private static void processStyleAlign(Map<String, Object> styleAlign, Map<String, Object> newStyleAlign, String key) {
        newStyleAlign.put("align", styleAlign.getOrDefault("align", StringUtils.EMPTY));

        Double defaultWidth = (Double) styleAlign.getOrDefault("width", Constants.DEFAULT_COLUMN_WIDTH);
        Object widthRow = styleAlign.getOrDefault("widthRow", Collections.emptyMap());
        if (widthRow instanceof Map) {
            Map<String, Double> widthRowMap = (Map<String, Double>) widthRow;
            Double lengthWidth = widthRowMap.get(key);
            if (lengthWidth != null) {
                newStyleAlign.put("width", lengthWidth);
            } else {
                newStyleAlign.put("width", defaultWidth);
            }
        } else {
            newStyleAlign.put("width", defaultWidth);
        }
    }
}
