package com.xdp.service.erp;

/**
 * PO Mua sắm vừa được duyệt. Phát trong giao dịch duyệt; {@link PurchaseOrderErpSyncListener} chỉ chạy
 * khi giao dịch đó đã commit.
 */
public record PurchaseOrderApprovedEvent(Long companyId, String userId, Long purchaseOrderId) {
}
