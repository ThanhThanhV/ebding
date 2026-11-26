package com.xdp.service;

import com.xdp.dto.ItemDto;
import com.xdp.lib.exceptions.BusinessException;
import com.xdp.model.PriceBank;
import com.xdp.repository.PriceBankRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * Chuyển price_bank.item_id từ danh mục ebidding-md-v2 sang danh mục MD mới theo mã hàng
 * ({@link PriceBankService#migrateItemIds}) và các hàm tiện ích của {@link ItemCatalogV2Service}.
 */
@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class PriceBankItemCatalogMigrationTest {

    @Mock PriceBankRepository priceBankRepository;
    @Mock CallMdService callMdService;
    @Mock ItemCatalogV2Service itemCatalogV2;
    @Mock UnitNameResolver unitNameResolver;
    @Mock MdService mdService;
    @InjectMocks PriceBankService service;

    private static PriceBank row(long id, Long itemId, String catalog) {
        PriceBank p = new PriceBank();
        p.setId(id);
        p.setItemId(itemId);
        p.setItemCatalog(catalog);
        return p;
    }

    private static ItemDto oldItem(long id, String code) {
        ItemDto i = new ItemDto();
        i.setId(id);
        i.setCode(code);
        return i;
    }

    private static ItemCatalogV2Service.Item newItem(long id, String code) {
        ItemCatalogV2Service.Item i = new ItemCatalogV2Service.Item();
        i.setId(id);
        i.setCode(code);
        return i;
    }

    private void givenCatalogs() {
        when(callMdService.getAllItem(7L)).thenReturn(List.of(oldItem(11L, "VT_A"), oldItem(12L, "VT_B"), oldItem(13L, "VT_OLD_ONLY")));
        Map<String, ItemCatalogV2Service.Item> byCode = new LinkedHashMap<>();
        byCode.put("VT_A", newItem(9001L, "VT_A"));
        byCode.put("VT_B", newItem(9002L, "VT_B"));
        when(itemCatalogV2.itemsByCode(7L)).thenReturn(byCode);
    }

    @Test
    @SuppressWarnings("unchecked")
    void migratesByCodeSkipsMarkedRowsAndReportsUnmatched() {
        givenCatalogs();
        PriceBank a = row(1, 11L, null);
        PriceBank b = row(2, 12L, null);
        PriceBank alreadyV2 = row(3, 11L, PriceBank.ITEM_CATALOG_V2); // id 11 nhưng đã là id MD mới → không đụng
        PriceBank missingNew = row(4, 13L, null);  // có trong danh mục cũ, không có mã ở danh mục mới
        PriceBank missingOld = row(5, 99L, null);  // không có trong danh mục cũ (vd hàng ngừng dùng)
        when(priceBankRepository.findAllByCompanyId(7L)).thenReturn(List.of(a, b, alreadyV2, missingNew, missingOld));

        Map<String, Object> result = service.migrateItemIds(7L, false);

        assertEquals(4, result.get("pending"));
        assertEquals(2, result.get("migrated"));
        assertEquals(9001L, a.getItemId());
        assertEquals(PriceBank.ITEM_CATALOG_V2, a.getItemCatalog());
        assertEquals(9002L, b.getItemId());
        assertEquals(11L, alreadyV2.getItemId());
        assertEquals(13L, missingNew.getItemId());
        assertNull(missingNew.getItemCatalog());
        List<Map<String, Object>> unmatched = (List<Map<String, Object>>) result.get("unmatched");
        assertEquals(List.of(4L, 5L), unmatched.stream().map(m -> m.get("id")).toList());
        assertEquals("VT_OLD_ONLY", unmatched.get(0).get("itemCode"));

        ArgumentCaptor<List<PriceBank>> saved = ArgumentCaptor.forClass(List.class);
        verify(priceBankRepository).saveAll(saved.capture());
        assertEquals(List.of(a, b), saved.getValue());
    }

    @Test
    void dryRunDoesNotSave() {
        givenCatalogs();
        when(priceBankRepository.findAllByCompanyId(7L)).thenReturn(List.of(row(1, 11L, null)));

        Map<String, Object> result = service.migrateItemIds(7L, true);

        assertEquals(1, result.get("migrated"));
        verify(priceBankRepository, never()).saveAll(any());
    }

    @Test
    void stopsWhenNewCatalogUnreadable() {
        when(callMdService.getAllItem(7L)).thenReturn(List.of(oldItem(11L, "VT_A")));
        when(itemCatalogV2.itemsByCode(7L)).thenReturn(Map.of());
        when(priceBankRepository.findAllByCompanyId(7L)).thenReturn(List.of(row(1, 11L, null)));

        assertThrows(BusinessException.class, () -> service.migrateItemIds(7L, false));
        verify(priceBankRepository, never()).saveAll(any());
    }

    @Test
    void nothingPendingSkipsCatalogCalls() {
        when(priceBankRepository.findAllByCompanyId(7L)).thenReturn(List.of(row(1, 9001L, PriceBank.ITEM_CATALOG_V2)));

        Map<String, Object> result = service.migrateItemIds(7L, false);

        assertEquals(0, result.get("pending"));
        verifyNoInteractions(callMdService, itemCatalogV2);
    }

    @Test
    void catalogHelpers() {
        ItemCatalogV2Service.Category root = new ItemCatalogV2Service.Category();
        root.setId(1L);
        root.setName("Điện");
        ItemCatalogV2Service.Category child = new ItemCatalogV2Service.Category();
        child.setId(2L);
        child.setParentId(1L);
        child.setName("Đèn");
        assertEquals(List.of("Điện", "Đèn"), ItemCatalogV2Service.groupHierarchyNames(2L, Map.of(1L, root, 2L, child)));

        ItemCatalogV2Service.Attribute len = new ItemCatalogV2Service.Attribute();
        len.setCode("Dai");
        len.setName("Dài ( mm)");
        len.setValues(List.of(200));
        ItemCatalogV2Service.Attribute brand = new ItemCatalogV2Service.Attribute();
        brand.setCode("BRAND");
        brand.setName("Thương hiệu");
        brand.setValues(List.of("Rạng Đông"));
        ItemCatalogV2Service.Attribute empty = new ItemCatalogV2Service.Attribute();
        empty.setCode("X");
        empty.setValues(Arrays.asList(null, ""));
        List<ItemCatalogV2Service.Attribute> attrs = List.of(len, brand, empty);

        assertEquals("Dài ( mm): 200; Thương hiệu: Rạng Đông", ItemCatalogV2Service.formatAttributes(attrs));
        assertEquals("Rạng Đông", ItemCatalogV2Service.attributeValue(attrs, "THUONG_HIEU", "brand"));
        assertEquals("", ItemCatalogV2Service.attributeValue(attrs, "MODEL"));
    }
}
