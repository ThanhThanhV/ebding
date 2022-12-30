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


    @Query(value = "select pri " +
            "from PurchaseRequisition pr " +
            "         join PurchaseRequisitionItem pri " +
            "              on pr.id = pri.purchaseRequisitionId " +
            "where pr.companyId = :companyId " +
            "  and pr.prNumber in (:prNumbers) " +
            "  and pri.materialCode not in ( " +
            "    select pri.materialCode " +
            "    from PurchaseRequisitionItem pri " +
            "             join BiddingPackageItem bpi " +
            "                  on pri.materialCode = bpi.materialCode " +
            "    where pri.companyId = :companyId " +
            "      and bpi.prNumber in (:prNumbers) " +
            ")"
    )
    Page<PurchaseRequisitionItem> findAvailablePrItem(@Param("companyId") Long companyId,
                                                      @Param("prNumbers") Set<String> prNumbers, Pageable pageable);
}
