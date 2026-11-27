package com.xdp.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.client.RestTemplate;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/** Cổng nhà cung cấp lấy danh mục hàng MD mới: chào hàng theo công ty BÊN MUA (getSource); danh sách gọn {id, code, name, unit}. */
@ExtendWith(MockitoExtension.class)
class QuotationItemCatalogTest {

    @Mock SystemConfigService systemConfigService;
    @Mock ItemCatalogV2Service itemCatalogV2;
    @InjectMocks QuotationService service;

    @Test
    void quotationUsesSourceCompany() {
        when(systemConfigService.getSource(100L, "vendor-user")).thenReturn(7L);
        List<Map<String, Object>> rows = List.of(Map.of("id", 9001L, "code", "VT_A"));
        when(itemCatalogV2.simpleList(7L)).thenReturn(rows);

        assertEquals(rows, service.itemCatalog(100L, "vendor-user"));
    }

    @Test
    void simpleListKeepsActiveItemsWithCode() {
        RestTemplate rt = mock(RestTemplate.class);
        ItemCatalogV2Service catalog = new ItemCatalogV2Service(rt, mock(UnitNameResolver.class));
        ReflectionTestUtils.setField(catalog, "headers", "{}");
        ReflectionTestUtils.setField(catalog, "md", "http://md");
        when(rt.exchange(eq("http://md/v2/item/list"), eq(HttpMethod.POST), any(HttpEntity.class), eq(String.class)))
                .thenReturn(ResponseEntity.ok("{\"data\":[{\"id\":9001,\"code\":\"VT_A\",\"name\":\"Bóng đèn\",\"unit\":\"UNIT\"},"
                        + "{\"id\":9002,\"name\":\"Không mã\"}]}"));

        List<Map<String, Object>> rows = catalog.simpleList(7L);

        assertEquals(1, rows.size());
        assertEquals(Map.of("id", 9001L, "code", "VT_A", "name", "Bóng đèn", "unit", "UNIT"), rows.get(0));
    }
}
