package com.xdp.repository;

import com.xdp.lib.repo.BaseRepo;
import com.xdp.model.PurchaseRequisitionItem;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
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

    @Query(value = "select puri  " +
            "from PurchaseRequisitionItem puri " +
            "join PurchaseRequisition pr on puri.purchaseRequisitionId = pr.id " +
            "where pr.companyId = :companyId " +
            "and pr.id in (:prIds) " +
            "and pr.status = 1 " +
            "and puri.id not in ( " +
                "select pri.id " +
                "from PurchaseRequisitionItem pri " +
                "join BiddingPackageItem bipi " +
                "on pri.id = bipi.prItemId " +
                "where pri.companyId = :companyId " +
                "and bipi.status = 1" +
            ") "
    )
    Page<PurchaseRequisitionItem> findAvailablePrItem(@Param("companyId") Long companyId,
                                                      @Param("prIds") Set<String> prIds, Pageable pageable);
}
