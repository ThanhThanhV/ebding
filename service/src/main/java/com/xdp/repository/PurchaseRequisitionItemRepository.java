package com.xdp.repository;

import com.xdp.lib.repo.BaseRepo;
import com.xdp.model.PurchaseRequisitionItem;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PurchaseRequisitionItemRepository extends BaseRepo<PurchaseRequisitionItem, String> {
    List<PurchaseRequisitionItem> findByCompanyIdAndPurchaseRequisitionId(Long companyId, String purchaseRequisitionId);
}
