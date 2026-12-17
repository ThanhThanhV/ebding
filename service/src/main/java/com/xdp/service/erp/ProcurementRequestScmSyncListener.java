package com.xdp.service.erp;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

/**
 * Tự đồng bộ YCMS sang PR scm-po sau khi YCMS được duyệt.
 *
 * <p>{@code AFTER_COMMIT}: giao dịch duyệt rollback thì không sang scm-po. {@code @Async}: workflow đang chờ
 * phản hồi {@code /procurement-request/sync-approve}, không bắt nó chờ thêm scm-po.
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class ProcurementRequestScmSyncListener {

    private final ProcurementRequestScmSyncService syncService;

    @Async
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT, fallbackExecution = true)
    public void onApproved(ProcurementRequestScmApprovedEvent event) {
        log.info("scm-pr: YCMS {} (tenant {}) đã duyệt, đồng bộ sang PR scm-po",
                event.procurementRequestId(), event.companyId());
        syncService.syncAfterApproval(event.companyId(), event.userId(), event.procurementRequestId());
    }
}
