package com.xdp.repository;

import com.xdp.lib.repo.BaseRepo;
import com.xdp.model.PurchaseOrderItem;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Set;

@Repository
public interface PurchaseOrderItemRepository extends BaseRepo<PurchaseOrderItem, Long> {
    List<PurchaseOrderItem> findAllByPurchaseOrderId(Long purchaseOrderid);
    List<PurchaseOrderItem> findAllByPurchaseOrderIdIn(Set<Long> purchaseOrderIds);
}
