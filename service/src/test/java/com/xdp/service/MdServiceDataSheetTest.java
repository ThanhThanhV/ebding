package com.xdp.service;

import com.xdp.dto.ItemScmDto;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.client.RestTemplate;

import java.time.Instant;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/** getDataSheet đọc danh mục hàng MD mới POST /v2/item/list (bảng item), không còn /scm/item/list (scm_item). */
class MdServiceDataSheetTest {

    private RestTemplate restTemplate;
    private MdService service;

    @BeforeEach
    void setUp() {
        restTemplate = mock(RestTemplate.class);
        service = new MdService(restTemplate);
        ReflectionTestUtils.setField(service, "headers", "{\"key\":\"k\"}");
        ReflectionTestUtils.setField(service, "md", "http://md");
    }

    @Test
    @SuppressWarnings({"unchecked", "rawtypes"})
    void callsV2ItemListWithUidAndParsesOffsetWithoutColon() {
        String body = "{\"success\":true,\"data\":[{\"id\":4001,\"code\":\"VT_DIEN_BONG\",\"name\":\"Bóng đèn\","
                + "\"unit\":\"UNIT\",\"status\":1,\"createBy\":\"u1\",\"createDate\":\"2026-11-20T09:10:56+0700\","
                + "\"itemAttributes\":[{\"code\":\"DAI\",\"values\":[200]}]}]}";
        when(restTemplate.exchange(anyString(), any(HttpMethod.class), any(HttpEntity.class), eq(String.class)))
                .thenReturn(ResponseEntity.ok(body));

        List<ItemScmDto> items = service.getDataSheet(7L);

        ArgumentCaptor<String> url = ArgumentCaptor.forClass(String.class);
        ArgumentCaptor<HttpMethod> method = ArgumentCaptor.forClass(HttpMethod.class);
        ArgumentCaptor<HttpEntity> entity = ArgumentCaptor.forClass(HttpEntity.class);
        verify(restTemplate).exchange(url.capture(), method.capture(), entity.capture(), eq(String.class));
        assertEquals("http://md/v2/item/list", url.getValue());
        assertEquals(HttpMethod.POST, method.getValue());
        assertEquals("7", entity.getValue().getHeaders().getFirst("cid"));
        assertEquals("system", entity.getValue().getHeaders().getFirst("uid"));
        assertEquals(1, ((Map<String, Object>) entity.getValue().getBody()).get("status"));

        assertEquals(1, items.size());
        assertEquals("VT_DIEN_BONG", items.get(0).getCode());
        assertEquals("UNIT", items.get(0).getUnit());
        assertEquals("u1", items.get(0).getCreateBy());
        assertEquals(Instant.parse("2026-11-20T02:10:56Z"), items.get(0).getCreateDate());
    }

    @Test
    void listBudgetParsesOffsetWithoutColon() {
        ReflectionTestUtils.setField(service, "bpcMdUrl", "http://bpc");
        String body = "{\"success\":true,\"data\":[{\"id\":1,\"code\":\"KM01\",\"name\":\"Mua sắm\",\"parentCode\":null,"
                + "\"createDate\":\"2026-11-20T09:10:56+0700\"},{\"id\":2,\"code\":\"KM0101\",\"name\":\"Thiết bị\","
                + "\"parentCode\":\"KM01\",\"modifiedDate\":\"2026-11-21T08:00:00+0700\"}]}";
        when(restTemplate.exchange(any(java.net.URI.class), eq(HttpMethod.POST), any(HttpEntity.class), eq(String.class)))
                .thenReturn(ResponseEntity.ok(body));

        List<com.xdp.dto.fm.AccountDTO> rows = service.listBudget(7L);

        assertEquals(2, rows.size());
        assertEquals("KM0101", rows.get(1).getCode());
        assertEquals("KM01", rows.get(1).getParentCode());
    }

    @Test
    void leafNodesKeepChildrenWhoseParentIsMissing() {
        com.xdp.utils.excel_helper.ExcelProcurementRequestUtils utils = mock(com.xdp.utils.excel_helper.ExcelProcurementRequestUtils.class,
                org.mockito.Mockito.CALLS_REAL_METHODS);
        com.xdp.dto.fm.AccountDTO root = com.xdp.dto.fm.AccountDTO.builder().code("A").build();
        com.xdp.dto.fm.AccountDTO child = com.xdp.dto.fm.AccountDTO.builder().code("A1").parentCode("A").build();
        com.xdp.dto.fm.AccountDTO orphan = com.xdp.dto.fm.AccountDTO.builder().code("B1").parentCode("B").build(); // cha B không có

        List<String> leaves = utils.getLeafNodes(List.of(root, child, orphan)).stream()
                .map(com.xdp.dto.fm.AccountDTO::getCode).toList();

        assertEquals(List.of("A1", "B1"), leaves);
    }

    @Test
    void errorResponseReturnsEmptyList() {
        when(restTemplate.exchange(anyString(), any(HttpMethod.class), any(HttpEntity.class), eq(String.class)))
                .thenReturn(ResponseEntity.ok("{\"success\":false,\"message\":\"denied\",\"data\":null}"));

        assertTrue(service.getDataSheet(7L).isEmpty());
    }
}
