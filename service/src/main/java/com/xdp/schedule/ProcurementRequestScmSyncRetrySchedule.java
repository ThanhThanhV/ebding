package com.xdp.schedule;

import com.xdp.repository.ProcurementRequestRepo;
import com.xdp.service.erp.ProcurementRequestScmSyncService;
import com.xdp.utils.enums.ErpSyncStateEnum;
import com.xdp.utils.enums.ProcurementRequestStateEnum;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.PageRequest;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.time.Instant;
import java.util.List;

/**
 * Tự thử lại các YCMS đã duyệt mà đồng bộ sang PR scm-po bị lỗi (scm-po tạm không phản hồi, mạng...), để lỗi tạm
 * thời không cần ai bấm đồng bộ tay. Chỉ thử trong {@code nspace.scm-pr-sync.retry-window} kể từ lần lỗi gần nhất,
 * lỗi dữ liệu sẽ không tự hết nên không thử mãi. Nhiều instance chạy cùng lúc vẫn an toàn: mỗi lần đồng bộ phải
 * giành được bản ghi ({@code claimScmSync}) mới gọi scm-po.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class ProcurementRequestScmSyncRetrySchedule {

    private static final int BATCH = 50;

    private final ProcurementRequestRepo procurementRequestRepo;
    private final ProcurementRequestScmSyncService syncService;

    @Value("${nspace.scm-pr-sync.retry-window:24h}")
    private Duration retryWindow;

    @Scheduled(cron = "${nspace.scm-pr-sync.retry-cron:0 */30 * * * ?}")
    public void retryFailed() {
        Instant now = Instant.now();
        List<Object[]> rows;
        try {
            rows = procurementRequestRepo.findScmSyncRetry(
                    List.of(ProcurementRequestStateEnum.APPROVED.getValue(), ProcurementRequestStateEnum.COMPLETED.getValue()),
                    ErpSyncStateEnum.FAILED.getValue(),
                    ErpSyncStateEnum.SYNCING.getValue(),
                    now.minus(Duration.ofMinutes(10)),
                    now.minus(retryWindow),
                    PageRequest.of(0, BATCH));
        } catch (Exception ex) {
            log.error("scm-pr: không đọc được danh sách YCMS cần đồng bộ lại: {}", ex.getMessage(), ex);
            return;
        }
        if (rows.isEmpty()) {
            return;
        }
        log.info("scm-pr: thử đồng bộ lại {} YCMS sang PR scm-po", rows.size());
        for (Object[] row : rows) {
            Long cid = ((Number) row[0]).longValue();
            Long id = ((Number) row[1]).longValue();
            // syncAfterApproval không ném lỗi, tự bỏ qua khi công ty đã tắt tích hợp
            syncService.syncAfterApproval(cid, "system", id);
        }
    }
}
