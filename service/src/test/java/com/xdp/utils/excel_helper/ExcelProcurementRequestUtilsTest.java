package com.xdp.utils.excel_helper;

import com.xdp.dto.ItemScmDto;
import com.xdp.dto.OrgDto;
import com.xdp.lib.utils.MessageContext;
import com.xdp.process.ExcelHeader;
import com.xdp.service.ItemCatalogV2Service;
import com.xdp.service.MdService;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFDataValidation;
import org.apache.poi.xssf.usermodel.XSSFSheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;

import java.io.ByteArrayInputStream;
import java.time.Instant;
import java.util.*;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * File mẫu import HHDV của yêu cầu mua sắm (GET /procurement-request/export-template):
 * cột Mã HHDV chọn dạng "Mã - Tên", có cột Mục đích mua sắm, không còn cột Thuế / Thành tiền sau thuế.
 * Bố cục cột phải khớp với FE RequestItemImport.js.
 */
class ExcelProcurementRequestUtilsTest {

    private XSSFWorkbook export(boolean isNotCurrency) throws Exception {
        MdService md = mock(MdService.class);
        ItemCatalogV2Service catalog = mock(ItemCatalogV2Service.class);
        when(md.getDataSheet(anyLong())).thenReturn(List.of(
                ItemScmDto.builder().id(1L).code("VT-001").name("Ống thép").unit("Cái").createDate(Instant.now()).build(),
                ItemScmDto.builder().id(2L).code("VT-002").name("Van bi").unit("Bộ").build()));
        when(md.listUnitMDM(anyLong())).thenReturn(List.of());
        when(md.listBudget(anyLong())).thenReturn(List.of());
        when(md.getAllCurrencyMDM(anyLong())).thenReturn(List.of());
        when(md.getOrgList(anyLong())).thenReturn(List.of(OrgDto.builder().code("P1").name("Phòng 1").build()));
        when(md.getByUserMappingIds(anyLong(), anyList())).thenReturn(List.of());
        when(catalog.legacyItems(anyLong(), any(), anyBoolean())).thenReturn(List.of());

        try (MockedStatic<MessageContext> msg = mockStatic(MessageContext.class)) {
            msg.when(() -> MessageContext.getMessage(anyString())).thenAnswer(inv -> inv.getArgument(0));
            List<ExcelHeader> headers = new ArrayList<>();
            for (String code : List.of("stt", "item-code", "item-name", "explain", "purchase-purpose", "item-spec",
                    "item-unit", "item-quantity", "item-price", "item-total", "org-code", "budget")) {
                headers.add(new ExcelHeader(code, code, new HashMap<>()));
            }
            byte[] bytes = new ExcelProcurementRequestUtils(1L, headers, md, catalog, "budget", isNotCurrency)
                    .processExportData(1L);
            return new XSSFWorkbook(new ByteArrayInputStream(bytes));
        }
    }

    @Test
    void itemCodeDropdownShowsCodeAndNameAndFormulasResolveIt() throws Exception {
        try (XSSFWorkbook wb = export(true)) {
            XSSFSheet sheet = wb.getSheetAt(0);
            // Dropdown cột B lấy từ cột "Mã - Tên" của sheet Data
            assertThat(wb.getName("ListItem").getRefersToFormula()).isEqualTo("Data!$I$2:$I$3");
            assertThat(wb.getSheet("Data").getRow(1).getCell(8).getStringCellValue()).isEqualTo("VT-001 - Ống thép");

            // Dòng dữ liệu đầu tiên = dòng 6 (index 5)
            Row r = sheet.getRow(5);
            r.getCell(1).setCellValue("VT-001 - Ống thép");   // chọn từ dropdown
            r.getCell(7).setCellValue(2);                     // Số lượng (H)
            r.getCell(8).setCellValue(1000);                  // Đơn giá (I)
            Row r2 = sheet.getRow(6);
            r2.getCell(1).setCellValue("VT-002");             // dán mã trực tiếp

            FormulaEvaluator ev = wb.getCreationHelper().createFormulaEvaluator();
            ev.evaluateAll();
            DataFormatter fmt = new DataFormatter();
            assertThat(fmt.formatCellValue(r.getCell(0), ev)).isEqualTo("1");
            assertThat(fmt.formatCellValue(r.getCell(2), ev)).isEqualTo("Ống thép"); // Tên (C)
            assertThat(fmt.formatCellValue(r.getCell(6), ev)).isEqualTo("Cái");      // ĐVT (G)
            assertThat(ev.evaluate(r.getCell(9)).getNumberValue()).isEqualTo(2000);  // Thành tiền trước thuế (J)
            assertThat(fmt.formatCellValue(r2.getCell(2), ev)).isEqualTo("Van bi");

            // Không có ô thuế sau Thành tiền: K = Phòng ban, L = Ngân sách, không có M
            assertThat(r.getCell(12)).isNull();

            Map<String, List<String>> validations = new HashMap<>();
            for (var v : sheet.getDataValidations()) {
                String ref = v.getRegions().getCellRangeAddresses()[0].formatAsString();
                List<String> values = v.getValidationConstraint().getExplicitListValues() != null
                        ? List.of(v.getValidationConstraint().getExplicitListValues())
                        : List.of(v.getValidationConstraint().getFormula1());
                validations.put(ref, values);
                assertThat(v).isInstanceOf(XSSFDataValidation.class);
            }
            assertThat(validations.get("B6:B505")).containsExactly("ListItem");
            assertThat(validations.get("E6:E505")).containsExactly("Mua mới", "Dự phòng", "Thay thế");
            assertThat(validations.get("K6:K505")).containsExactly("ListOrg");
            assertThat(validations.get("L6:L505")).containsExactly("ListBudget");
        }
    }

    @Test
    void currencyColumnShiftsTotalOrgAndBudget() throws Exception {
        try (XSSFWorkbook wb = export(false)) {
            XSSFSheet sheet = wb.getSheetAt(0);
            Set<String> refs = new HashSet<>();
            sheet.getDataValidations().forEach(v -> refs.add(v.getRegions().getCellRangeAddresses()[0].formatAsString()));
            // J = Tiền tệ, K = Thành tiền trước thuế, L = Phòng ban, M = Ngân sách
            assertThat(refs).contains("J6:J505", "L6:L505", "M6:M505");
            assertThat(sheet.getRow(5).getCell(10).getCellFormula()).startsWith("IF(AND(H6<>\"\",I6<>\"\")");
        }
    }
}
