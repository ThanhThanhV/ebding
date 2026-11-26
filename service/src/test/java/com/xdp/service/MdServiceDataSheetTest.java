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
    void errorResponseReturnsEmptyList() {
        when(restTemplate.exchange(anyString(), any(HttpMethod.class), any(HttpEntity.class), eq(String.class)))
                .thenReturn(ResponseEntity.ok("{\"success\":false,\"message\":\"denied\",\"data\":null}"));

        assertTrue(service.getDataSheet(7L).isEmpty());
    }
}
