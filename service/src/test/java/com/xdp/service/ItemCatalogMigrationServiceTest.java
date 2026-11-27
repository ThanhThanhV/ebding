package com.xdp.service;

import com.xdp.dto.ItemDto;
import com.xdp.model.PriceBank;
import com.xdp.model.PriceStandardDetail;
import com.xdp.model.ProcurementPlanItem;
import com.xdp.model.QuotationItem;
import com.xdp.repository.PriceStandardDetailRepository;
import com.xdp.repository.ProcurementPlanItemRepository;
import com.xdp.repository.QuotationItemRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.client.RestTemplate;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/** Chuyển id hàng KHMS / giá chuẩn sang danh mục MD mới và dựng ItemDto kiểu cũ từ /v2/item. */
@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class ItemCatalogMigrationServiceTest {

    @Mock PriceBankService priceBankService;
    @Mock ProcurementPlanItemRepository procurementPlanItemRepository;
    @Mock PriceStandardDetailRepository priceStandardDetailRepository;
    @Mock QuotationItemRepository quotationItemRepository;
    @Mock com.xdp.repository.NegotiationContractReportRepository negotiationContractReportRepository;
    @Mock com.xdp.repository.SupplierPreQualificationFormRepo supplierPreQualificationFormRepo;
    @Mock MdService mdService;
    @Mock CallMdService callMdService;
    @Mock ItemCatalogV2Service itemCatalogV2;
    @InjectMocks ItemCatalogMigrationService service;

    private static ItemDto oldItem(long id, String code) {
        ItemDto i = new ItemDto();
        i.setId(id);
        i.setCode(code);
        return i;
    }

    private static ItemCatalogV2Service.Item newItem(long id, String code, Long groupId) {
        ItemCatalogV2Service.Item i = new ItemCatalogV2Service.Item();
        i.setId(id);
        i.setCode(code);
        i.setGoodsGroupId(groupId);
        return i;
    }

    @Test
    @SuppressWarnings("unchecked")
    void migratesPlanAndStandardRowsByCodeAndRegroups() {
        when(callMdService.getAllItem(7L)).thenReturn(List.of(oldItem(11L, "VT_A"), oldItem(12L, "VT_GONE")));
        when(itemCatalogV2.itemsByCode(7L)).thenReturn(Map.of("VT_A", newItem(9001L, "VT_A", 501L)));
        when(priceBankService.migrateItemIds(7L, false)).thenReturn(Map.of("migrated", 0));

        ProcurementPlanItem plan = new ProcurementPlanItem();
        plan.setId(1L);
        plan.setItemId(11L);
        plan.setItemGroupId(77L);
        ProcurementPlanItem planDone = new ProcurementPlanItem();
        planDone.setId(2L);
        planDone.setItemId(11L);
        planDone.setItemCatalog(PriceBank.ITEM_CATALOG_V2);
        when(procurementPlanItemRepository.findAllByCompanyId(7L)).thenReturn(List.of(plan, planDone));

        PriceStandardDetail std = new PriceStandardDetail();
        std.setId(3L);
        std.setItemId(12L); // mã VT_GONE không có ở danh mục mới
        when(priceStandardDetailRepository.findAllByCompanyId(7L)).thenReturn(List.of(std));

        QuotationItem quote = new QuotationItem();
        quote.setId(4L);
        quote.setItemId(11L);
        quote.setItemDedailsId(888L);
        when(quotationItemRepository.findAllByCompanyId(7L)).thenReturn(List.of(quote));

        Map<String, Object> result = service.migrate(7L, false);

        // Chào hàng: chuyển id, bỏ id thông số danh mục cũ
        assertEquals(9001L, quote.getItemId());
        assertNull(quote.getItemDedailsId());
        assertEquals(PriceBank.ITEM_CATALOG_V2, quote.getItemCatalog());
        verify(quotationItemRepository).saveAll(List.of(quote));

        assertEquals(9001L, plan.getItemId());
        assertEquals(501L, plan.getItemGroupId());
        assertEquals(PriceBank.ITEM_CATALOG_V2, plan.getItemCatalog());
        assertEquals(11L, planDone.getItemId());
        verify(procurementPlanItemRepository).saveAll(List.of(plan));

        assertEquals(12L, std.getItemId());
        assertNull(std.getItemCatalog());
        Map<String, Object> stdReport = (Map<String, Object>) result.get("priceStandardDetail");
        assertEquals(0, stdReport.get("migrated"));
        assertEquals(1, ((List<?>) stdReport.get("unmatched")).size());
        verify(priceStandardDetailRepository, never()).saveAll(any());
    }

    @Test
    void dryRunDoesNotSave() {
        when(callMdService.getAllItem(7L)).thenReturn(List.of(oldItem(11L, "VT_A")));
        when(itemCatalogV2.itemsByCode(7L)).thenReturn(Map.of("VT_A", newItem(9001L, "VT_A", null)));
        ProcurementPlanItem plan = new ProcurementPlanItem();
        plan.setId(1L);
        plan.setItemId(11L);
        when(procurementPlanItemRepository.findAllByCompanyId(7L)).thenReturn(List.of(plan));
        when(quotationItemRepository.findAllByCompanyId(7L)).thenReturn(List.of());
        when(priceStandardDetailRepository.findAllByCompanyId(7L)).thenReturn(List.of());

        service.migrate(7L, true);

        verify(procurementPlanItemRepository, never()).saveAll(any());
        verify(priceBankService).migrateItemIds(7L, true);
    }

    @Test
    @SuppressWarnings({"unchecked", "rawtypes"})
    void legacyItemsMapsUnitGroupAndAttributes() {
        RestTemplate rt = mock(RestTemplate.class);
        UnitNameResolver resolver = mock(UnitNameResolver.class);
        UnitNames unitNames = mock(UnitNames.class);
        when(resolver.forCompany(7L)).thenReturn(unitNames);
        when(unitNames.idOfCode("UNIT")).thenReturn("55");
        ItemCatalogV2Service catalog = new ItemCatalogV2Service(rt, resolver);
        ReflectionTestUtils.setField(catalog, "headers", "{}");
        ReflectionTestUtils.setField(catalog, "md", "http://md");
        when(rt.exchange(eq("http://md/v2/item/list"), eq(HttpMethod.POST), any(HttpEntity.class), eq(String.class)))
                .thenReturn(ResponseEntity.ok("{\"data\":[{\"id\":9001,\"code\":\"VT_A\",\"name\":\"Bóng\",\"unit\":\"UNIT\","
                        + "\"goodsGroupId\":501,\"goodsTypeId\":601,\"createDate\":\"2026-11-20T09:10:56+0700\"}]}"));
        when(rt.exchange(eq("http://md/v2/item/attributes/lookup"), eq(HttpMethod.POST), any(HttpEntity.class), eq(String.class)))
                .thenReturn(ResponseEntity.ok("{\"data\":{\"9001\":[{\"code\":\"DAI\",\"name\":\"Dài\",\"values\":[200]},"
                        + "{\"code\":\"X\",\"name\":\"Rỗng\",\"values\":[]}]}}"));

        List<ItemDto> items = catalog.legacyItems(7L, 1, true);

        assertEquals(1, items.size());
        ItemDto i = items.get(0);
        assertEquals(9001L, i.getId());
        assertEquals("55", i.getUnitId());
        assertEquals(501L, i.getItemGroupId());
        assertEquals(601L, i.getItemType());
        assertEquals(1, i.getItemDetails().size());
        assertEquals("Dài", i.getItemDetails().get(0).getIndicator());
        assertEquals("200", i.getItemDetails().get(0).getValue());
    }

    @Test
    void negotiationOriginIdsBecomeNames() {
        com.xdp.dto.OriginDto vn = new com.xdp.dto.OriginDto();
        vn.setId(5L);
        vn.setName("Việt Nam");
        when(mdService.listOriginDto(7L)).thenReturn(List.of(vn));
        com.xdp.model.NegotiationContractReport report = new com.xdp.model.NegotiationContractReport();
        report.setId(1L);
        report.setPart("[{\"partCode\":\"P1\",\"totalPrice\":[{\"origin\":5},{\"origin\":\"Nhật Bản\"},{\"origin\":99}]}]");
        when(negotiationContractReportRepository.findAllByCompanyId(7L)).thenReturn(List.of(report));

        Map<String, Object> out = service.migrateNegotiationOrigins(7L, false);

        assertTrue(report.getPart().contains("\"origin\":\"Việt Nam\""));
        assertTrue(report.getPart().contains("\"origin\":\"Nhật Bản\""));   // chữ nhà thầu nhập giữ nguyên
        assertTrue(report.getPart().contains("\"origin\":99"));            // id không có trong danh mục cũ giữ nguyên
        assertEquals(1, out.get("originValues"));
        assertEquals(1, ((List<?>) out.get("unmatched")).size());
        verify(negotiationContractReportRepository).saveAll(List.of(report));
    }

    @Test
    void prequalificationItemIdsInJsonAreMigrated() {
        com.xdp.model.SupplierPreQualificationForm form = new com.xdp.model.SupplierPreQualificationForm();
        form.setId(3L);
        form.setOperationalExperience("{\"expForeign\":{\"items\":[{\"id\":\"a\",\"itemId\":11},{\"id\":\"b\",\"itemId\":\"12\"}]},"
                + "\"note\":\"x\"}");
        com.xdp.model.SupplierPreQualificationForm done = new com.xdp.model.SupplierPreQualificationForm();
        done.setId(4L);
        done.setItemCatalog(PriceBank.ITEM_CATALOG_V2);
        done.setOperationalExperience("{\"items\":[{\"itemId\":11}]}");
        when(supplierPreQualificationFormRepo.findAllByCompanyId(7L)).thenReturn(List.of(form, done));

        Map<String, Object> out = service.migratePrequalificationForms(7L, false,
                Map.of(11L, "VT_A", 12L, "VT_GONE"), Map.of("VT_A", newItem(9001L, "VT_A", null)));

        assertTrue(form.getOperationalExperience().contains("\"itemId\":9001"));
        assertTrue(form.getOperationalExperience().contains("\"itemId\":\"12\""));  // không có mã ở danh mục mới
        assertEquals(PriceBank.ITEM_CATALOG_V2, form.getItemCatalog());
        assertEquals("{\"items\":[{\"itemId\":11}]}", done.getOperationalExperience()); // đã V2 thì bỏ qua
        assertEquals(1, out.get("pending"));
        assertEquals(1, out.get("itemIdValues"));
        assertEquals(1, ((List<?>) out.get("unmatched")).size());
        verify(supplierPreQualificationFormRepo).saveAll(List.of(form));
    }
}
