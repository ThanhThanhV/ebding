package com.xdp.repository;

import com.xdp.lib.repo.BaseRepo;
import com.xdp.model.PurchaseRequisitionItem;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Set;

@Repository
public interface PurchaseRequisitionItemRepository extends BaseRepo<PurchaseRequisitionItem, String> {
    Page<PurchaseRequisitionItem> findByCompanyIdAndPurchaseRequisitionId
            (Long companyId, String purchaseRequisitionId, Pageable pageable);
    List<PurchaseRequisitionItem> findByCompanyIdAndPurchaseRequisitionIdAndItemNumberIn
            (Long companyId, String purchaseRequisitionId, List<String> itemNumbers);

    Page<PurchaseRequisitionItem> findByCompanyIdAndPurchaseRequisitionIdIn
            (Long companyId, Set<String> purchaseRequisitionIds, Pageable pageable);
}
