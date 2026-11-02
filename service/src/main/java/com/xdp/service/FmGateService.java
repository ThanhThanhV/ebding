package com.xdp.service;

import com.xdp.fm.sdk.api.SharedFmSupportAPI;
import com.xdp.lib.dto.RequestContext;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

/**
 * Cổng kiểm tra tenant có được bật tích hợp FM (kiểm soát ngân sách) hay không.
 *
 * fm-service chỉ xử lý giao dịch cho các company được khai trong
 * ConfigMap `nspace.fm-check.<source>.companies`. Với company KHÔNG nằm trong
 * danh sách đó, mọi endpoint `integrated-transaction/*` trả HTTP 200 kèm
 * object rỗng (budgetSpendingDTO = null, countError = null) thay vì báo lỗi.
 * Nếu không hỏi cổng này trước, bên gọi sẽ hiểu sai "object rỗng" thành
 * "không tìm thấy ngân sách" và chặn nghiệp vụ của tenant không dùng FM.
 */
@Service
@RequiredArgsConstructor
public class FmGateService {

    private static final Logger LOGGER = LoggerFactory.getLogger(FmGateService.class);

    /** Phải khớp key trong ConfigMap fm-service (`nspace.fm-check.<source>`). */
    public static final String EBIDDING_SOURCE = "ebidding-service-v2";

    private final SharedFmSupportAPI sharedFmSupportAPI;

    public boolean isFmEnabled(Long cid, String uid) {
        return isFmEnabled(cid, uid, EBIDDING_SOURCE);
    }

    public boolean isFmEnabled(Long cid, String uid, String source) {
        try {
            boolean enabled = Boolean.TRUE.equals(sharedFmSupportAPI.checkConfigFM(RequestContext.of(cid, uid), source));
            if (!enabled) {
                LOGGER.info("---> FM check disabled for source: {}, cid: {} -> skip FM integration", source, cid);
            }
            return enabled;
        } catch (Exception e) {
            // Không xác định được cấu hình -> giữ nguyên luồng kiểm soát ngân sách
            // để lỗi thật nổi lên, tránh âm thầm bỏ qua việc giữ ngân sách.
            LOGGER.warn("---> FM check config failed for source: {}, cid: {} -> treat as enabled, cause: {}",
                    source, cid, e.getMessage(), e);
            return true;
        }
    }
}
