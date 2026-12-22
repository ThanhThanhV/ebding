package com.xdp.service.erp;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.xdp.lib.dto.BaseResponse;
import com.xdp.lib.dto.RequestContext;
import com.xdp.lib.exceptions.BusinessException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.util.UriComponentsBuilder;

import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.List;
import java.util.Map;

/**
 * Gọi thẳng API PR của scm-po ({@code POST /pr-header/sync-external}) — không qua scm-po-sdk, để không phải
 * đợi phát hành bản SDK mới. Dùng chung cấu hình {@code nspace.service.scm-po.URL/key} với SDK.
 */
@Slf4j
@Component
public class ScmPoPrClient {

    private static final ObjectMapper MAPPER = new ObjectMapper()
            .configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);

    private final RestClient restClient;

    // Nhận cả URL lẫn url (cấu hình môi trường có nơi viết thường); thiếu thì báo rõ thay vì "URI is not absolute"
    @Value("${nspace.service.scm-po.URL:${nspace.service.scm-po.url:}}")
    private String scmPoServiceURL;

    @Value("${nspace.service.scm-po.key:nothing}")
    private String scmPoServiceKey;

    /**
     * RestClient riêng có timeout: lệnh huỷ chạy đồng bộ trong callback workflow, scm-po treo không được kéo
     * workflow treo theo. Bean RestClient chung ({@code RestClient.create()}) không có timeout nên không dùng thẳng.
     */
    public ScmPoPrClient(RestClient restClient,
                         @Value("${nspace.scm-pr-sync.connect-timeout:5s}") Duration connectTimeout,
                         @Value("${nspace.scm-pr-sync.read-timeout:30s}") Duration readTimeout) {
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(connectTimeout);
        factory.setReadTimeout(readTimeout);
        this.restClient = restClient.mutate().requestFactory(factory).build();
    }

    /**
     * Tạo hoặc cập nhật PR scm-po theo header.referType + header.referNo.
     *
     * @return {@code data} của scm-po: {@code {header: {...}, item: {...}}}
     * @throws BusinessException kèm thông điệp scm-po khi scm-po báo lỗi
     */
    public Map<String, Object> syncExternal(RequestContext context, Map<String, Object> request) {
        URI uri = UriComponentsBuilder.fromUriString(baseUrl())
                .path("/pr-header/sync-external")
                .build().encode().toUri();
        Object data = post(context, uri, request);
        if (data != null && !(data instanceof Map)) {
            throw new BusinessException("Phản hồi scm-po không đúng định dạng");
        }
        @SuppressWarnings("unchecked")
        Map<String, Object> map = (Map<String, Object>) data;
        return map;
    }

    /**
     * Huỷ PR scm-po đồng bộ từ chứng từ nguồn. scm-po từ chối khi PR đã có PO sử dụng.
     *
     * @return mã PR scm-po đã huỷ, null nếu bên scm-po không có PR nào ứng với nguồn
     */
    public String cancelExternal(RequestContext context, String referType, String referNo) {
        URI uri = UriComponentsBuilder.fromUriString(baseUrl())
                .path("/pr-header/sync-external/cancel")
                .queryParam("referType", referType)
                .queryParam("referNo", referNo)
                .build().encode().toUri();
        Object data = post(context, uri, null);
        return data == null ? null : String.valueOf(data);
    }

    /**
     * Các dòng của một PR scm-po ({@code GET /pr-transaction/header/{headerId}}), mỗi dòng ở dạng Map
     * (id, data, ...). Dùng để lấy id dòng PR scm-po sau khi đồng bộ.
     */
    @SuppressWarnings("unchecked")
    public List<Map<String, Object>> prLinesByHeader(RequestContext context, Long scmPrId) {
        URI uri = UriComponentsBuilder.fromUriString(baseUrl())
                .path("/pr-transaction/header/{headerId}")
                .buildAndExpand(scmPrId).encode().toUri();
        Object data = send(context, HttpMethod.GET, uri, null);
        if (data == null) {
            return List.of();
        }
        if (!(data instanceof List<?> list)) {
            throw new BusinessException("Phản hồi danh sách dòng PR scm-po không đúng định dạng");
        }
        return (List<Map<String, Object>>) list;
    }

    /**
     * Gọi nguyên {@code POST /pr-header/search-by} của scm-po và trả nguyên {@code data} (trang PR kèm dòng),
     * để API của ebidding trả đúng cấu trúc màn tạo PO đang dùng.
     */
    public Object prSearchBy(RequestContext context, Map<String, Object> search, int page, int size) {
        URI uri = UriComponentsBuilder.fromUriString(baseUrl())
                .path("/pr-header/search-by")
                .queryParam("page", page)
                .queryParam("size", size)
                .build().encode().toUri();
        return send(context, HttpMethod.POST, uri, search);
    }

    private Object post(RequestContext context, URI uri, Object request) {
        return send(context, HttpMethod.POST, uri, request);
    }

    private Object send(RequestContext context, HttpMethod method, URI uri, Object request) {
        RestClient.RequestBodySpec spec = restClient.method(method)
                .uri(uri)
                .contentType(MediaType.APPLICATION_JSON)
                .headers(h -> {
                    h.set("cid", String.valueOf(context.getCompanyId()));
                    h.set("uid", context.getRequester() == null || context.getRequester().isBlank()
                            ? "system" : context.getRequester());
                    h.set("key", scmPoServiceKey);
                });
        if (request != null) {
            spec.body(request);
        }
        String body = spec
                .exchange((req, res) -> {
                    byte[] bytes = res.getBody().readAllBytes();
                    String text = new String(bytes, StandardCharsets.UTF_8);
                    if (!res.getStatusCode().is2xxSuccessful() && text.isBlank()) {
                        throw new BusinessException("scm-po trả HTTP " + res.getStatusCode().value());
                    }
                    return text;
                });

        BaseResponse<Object> response;
        try {
            response = MAPPER.readValue(body, new TypeReference<BaseResponse<Object>>() {
            });
        } catch (Exception ex) {
            log.warn("scm-pr: phản hồi scm-po không đọc được: {}", abbreviate(body));
            throw new BusinessException("Phản hồi scm-po không hợp lệ: " + abbreviate(body));
        }
        if (response == null || !response.isSuccess()) {
            String message = response == null ? null : response.getMessage();
            throw new BusinessException("scm-po báo lỗi: " + (message == null || message.isBlank() ? abbreviate(body) : message));
        }
        return response.getData();
    }

    private String baseUrl() {
        String url = scmPoServiceURL == null ? "" : scmPoServiceURL.trim();
        if (!url.startsWith("http://") && !url.startsWith("https://")) {
            throw new BusinessException("Chưa cấu hình địa chỉ scm-po cho ebidding (nspace.service.scm-po.URL), giá trị hiện tại: '"
                    + url + "'");
        }
        return url;
    }

    private static String abbreviate(String s) {
        if (s == null) {
            return "";
        }
        return s.length() <= 500 ? s : s.substring(0, 500) + "…";
    }
}
