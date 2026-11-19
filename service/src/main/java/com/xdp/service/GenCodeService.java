package com.xdp.service;

import com.xdp.lib.exceptions.BusinessException;
import com.xdp.md.sdk.MdServiceShare;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

/**
 * Sinh mã tự động qua cấu hình sinh mã (gen-code-config) của md-service — cùng cách các service khác
 * (vd. mrp-service SupportService.generateCode), thay cho config-service {@code ConfigApi.genReserveCode}.
 *
 * <p>Cấu hình trên md: application = {@code nspace.application} (ebidding-service), refType = "autoCode",
 * refId = mã thực thể ({@link EntityType}).
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class GenCodeService {

    /** refId của cấu hình sinh mã trên md (gen-code-config). */
    public enum EntityType {
        bidding_evaluation("bidding_evaluation"),
        supplier_selection_result("supplier_selection_result");

        private final String value;

        EntityType(String value) {
            this.value = value;
        }

        public String getValue() {
            return value;
        }
    }

    private final MdServiceShare mdServiceShare;

    @Value("${nspace.application:ebidding-service}")
    private String application;

    public String generateCode(Long companyId, String userId, EntityType entityType) {
        return generateCode(companyId, userId, entityType, null);
    }

    public String generateCode(Long companyId, String userId, EntityType entityType, Map<String, Object> dataReplace) {
        Map<String, Object> payload = new HashMap<>();
        payload.put("application", application);
        payload.put("refType", "autoCode");
        payload.put("refId", entityType.getValue());
        if (dataReplace != null && !dataReplace.isEmpty()) {
            payload.put("dataReplace", dataReplace);
        }

        String code;
        try {
            code = mdServiceShare.genCodeByRef(companyId, userId, payload, true);
        } catch (Exception e) {
            log.error("GenCodeService.generateCode [{}] lỗi gọi md-service: {}", entityType, e.getMessage(), e);
            throw new BusinessException("Lỗi sinh mã tự động [MD-Service]: " + e.getMessage());
        }
        if (StringUtils.isBlank(code)) {
            throw new BusinessException("Chưa cấu hình sinh mã tự động cho " + application + " / " + entityType.getValue());
        }
        return code;
    }
}
