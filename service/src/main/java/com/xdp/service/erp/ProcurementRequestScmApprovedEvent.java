package com.xdp.service.erp;

/**
 * YCMS vừa được duyệt. Phát trong giao dịch duyệt; {@link ProcurementRequestScmSyncListener} chỉ chạy khi giao dịch
 * đó đã commit.
 */
public record ProcurementRequestScmApprovedEvent(Long companyId, String userId, Long procurementRequestId) {
}
