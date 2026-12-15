package com.xdp.handler;

import com.xdp.kafka.dto.EventRequest;
import com.xdp.kafka.handler.AbstractHandler;
import com.xdp.lib.tenant.TenantManager;
import com.xdp.service.PriceBankSyncService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Map;

/**
 * Sự kiện "phiếu nhập kho được duyệt" từ scm-inv (topic nspace.price-bank.inventory-receipt-topic) ⇒ ngân hàng giá:
 * giá nhập kho (nguồn giá 5). Lỗi chỉ ghi log — không chặn tiêu thụ các sự kiện sau.
 */
@Service
@Slf4j
public class InventoryReceiptApprovedHandler extends AbstractHandler<Map<String, Object>> {

    /** Tên sự kiện — scm-inv đặt cùng giá trị trong EventRequest.event. */
    public static final String EVENT = "InventoryReceiptApproved";

    @Autowired
    private PriceBankSyncService priceBankSyncService;
    @Autowired
    private TenantManager tenantManager;

    @Override
    public String getType() {
        return EVENT;
    }

    @Override
    public Object process(EventRequest<Map<String, Object>> request) {
        if (request == null || request.getPayload() == null) return null;
        Map<String, Object> payload = request.getPayload();
        Long cid = request.getCompanyId();
        if (cid == null && payload.get("companyId") != null) {
            cid = Long.valueOf(payload.get("companyId").toString());
        }
        if (cid == null) {
            log.warn("Ngân hàng giá: sự kiện nhập kho không có companyId — bỏ qua: {}", payload.get("code"));
            return null;
        }
        try {
            tenantManager.setCurrentTenant(String.valueOf(cid));
            return priceBankSyncService.onInventoryReceiptApproved(cid, payload);
        } catch (Exception e) {
            log.error("Ngân hàng giá: xử lý sự kiện nhập kho {} (cid={}) lỗi: {}", payload.get("code"), cid, e.getMessage(), e);
            return null;
        } finally {
            tenantManager.getCurrentTenant().remove();
        }
    }
}
