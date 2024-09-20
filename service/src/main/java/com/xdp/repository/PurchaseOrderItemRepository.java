package com.xdp.repository;

import com.xdp.lib.repo.BaseRepo;
import com.xdp.model.PurchaseOrderItem;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PurchaseOrderItemRepository extends BaseRepo<PurchaseOrderItem, Long> {
    List<PurchaseOrderItem> findAllByPurchaseOrderId(Long purchaseOrderid);
}
