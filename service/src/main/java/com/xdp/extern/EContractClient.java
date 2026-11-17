package com.xdp.extern;

import com.xdp.lib.dto.BaseResponse;
import com.xdp.lib.utils.HttpUtils;
import io.vertx.core.json.JsonObject;
import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.stereotype.Service;

import java.util.Collection;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

/**
 * Đọc hợp đồng bên contract-service (ui-econtract). Hợp đồng mua sắm nay quản lý ở eContract;
 * PO "Theo hợp đồng" ({@code objectType = ECONTRACT}) giữ {@code referenceItemId} = id HĐ bên đó.
 *
 * <p>Gọi S2S bằng key, nhưng contract-service vẫn lọc theo phạm vi xem của uid truyền sang
 * (ăn theo phân quyền eContract): người không được xem HĐ thì nhận null → không có số HĐ.
 *
 * <p>Lỗi ⇒ trả null/rỗng: thiếu số hợp đồng trên danh sách còn hơn chặn cả luồng PO.
 */
@Slf4j
@Service
public class EContractClient {

    @Value("${nspace.service.contract.url:}")
    private String contractUrl;

    @Value("${nspace.service.contract.key:nothing}")
    private String key;

    @PostConstruct
    void warnIfUnconfigured() {
        if (contractUrl == null || contractUrl.isBlank()) {
            log.error("THIEU CAU HINH nspace.service.contract.url — PO theo hop dong eContract se khong lay duoc so HD. "
                    + "Cum dev/beta doc ConfigMap, sua yml trong repo KHONG tu sang.");
        }
    }

    private HttpHeaders headers(Long cid, String uid) {
        HttpHeaders h = new HttpHeaders();
        h.set("uid", uid == null ? "system" : uid);
        h.set("cid", String.valueOf(cid));
        h.set("key", key);
        return h;
    }

    /** Chi tiết HĐ (ContractDTO dạng Map) hoặc null nếu không lấy được. */
    @SuppressWarnings("unchecked")
    public Map<String, Object> getById(Long cid, String uid, Long id) {
        if (id == null || contractUrl == null || contractUrl.isBlank()) {
            return null;
        }
        // contract-service kiểm tra phạm vi xem theo uid → phải truyền uid người dùng thật.
        String url = contractUrl + "/contract/" + id;
        try {
            HttpEntity<?> req = HttpUtils.createRequestEntity(HttpMethod.GET, headers(cid, uid), new JsonObject());
            BaseResponse<Map> resp = HttpUtils.internalRequest(url, HttpMethod.GET, req, Map.class);
            if (!resp.isSuccess() || resp.getData() == null) {
                log.warn("contract-service tra loi khi lay HD {}: {}", id, resp.getMessage());
                return null;
            }
            return (Map<String, Object>) resp.getData();
        } catch (Exception e) {
            log.warn("Lay hop dong eContract {} loi: {} — URL {}", id, e.getMessage(), url);
            return null;
        }
    }

    /** Số HĐ (code) theo id, null nếu không lấy được. */
    public String getContractNumber(Long cid, String uid, Long id) {
        Map<String, Object> contract = getById(cid, uid, id);
        Object code = contract == null ? null : contract.get("code");
        return code == null ? null : code.toString();
    }

    /** Số HĐ cho nhiều id — mỗi id một lần gọi (danh sách PO theo NCC thường ít HĐ). */
    public Map<Long, String> getContractNumbers(Long cid, String uid, Collection<Long> ids) {
        Map<Long, String> result = new HashMap<>();
        if (ids == null) {
            return result;
        }
        ids.stream().filter(Objects::nonNull).distinct().forEach(id -> {
            String code = getContractNumber(cid, uid, id);
            if (code != null) {
                result.put(id, code);
            }
        });
        return result;
    }
}
