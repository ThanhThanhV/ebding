package com.xdp.service.erp;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

/**
 * Tự đồng bộ PO Mua sắm sang PO mua hàng ERP khi PO được duyệt.
 *
 * <p>{@code AFTER_COMMIT}: chạy trước khi giao dịch duyệt commit thì đọc ra trạng thái cũ (chưa
 * APPROVED) và bỏ qua; còn nếu giao dịch duyệt rollback (FM lỗi...) thì không được sang ERP.
 * {@code @Async}: workflow đang chờ phản hồi {@code /sync-approve}, không bắt nó chờ thêm scm-po.
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class PurchaseOrderErpSyncListener {

    private final PurchaseOrderErpSyncService syncService;

    @Async
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT, fallbackExecution = true)
    public void onApproved(PurchaseOrderApprovedEvent event) {
        log.info("erp-po: PO {} (tenant {}) đã duyệt, đồng bộ sang ERP", event.purchaseOrderId(), event.companyId());
        syncService.syncAfterApproval(event.companyId(), event.userId(), event.purchaseOrderId());
    }
}
