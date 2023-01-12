package com.xdp.repository;

import com.xdp.dto.PurchaseRequisitionItemDto;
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

    @Query(value = "select r.remain_quantity as quantity,  r.* " +
                    "from (select isnull(p1.remain_quantity, puri.quantity) as remain_quantity, puri.* " +
                    "from ebidding_bsr_service.purchase_requisition_item puri " +
                    "left join ( " +
                    "   SELECT *, CAST((quantity - used_quantity) as INTEGER) as remain_quantity from ( " +
                    "       SELECT pri.id, sum(bpi.quantity) as used_quantity, pri.quantity " +
                    "       from ebidding_bsr_service.bidding_package_item bpi " +
                    "       join ebidding_bsr_service.purchase_requisition_item pri " +
                    "       on bpi.pr_item_id = pri.id " +
                    "       where bpi.status = 1 " +
                    "       and pri.purchase_requisition_id in (:prIds) " +
                    "       group by pri.id, pri.quantity " +
                    "   ) p " +
                    ") p1 " +
                    "on p1.id = puri.id " +
                    "join ebidding_bsr_service.purchase_requisition pr on puri.purchase_requisition_id = pr.id " +
                    "where pr.company_id = :companyId " +
                    "and pr.id in (:prIds) " +
                    "and pr.status = 1) r where r.remain_quantity > 0",

            countQuery = "select count(*) " +
                    "from (select isnull(p1.remain_quantity, puri.quantity) as remain_quantity, puri.* " +
                    "from ebidding_bsr_service.purchase_requisition_item puri " +
                    "left join ( " +
                    "   SELECT *, CAST((quantity - used_quantity) as INTEGER) as remain_quantity from ( " +
                    "       SELECT pri.id, sum(bpi.quantity) as used_quantity, pri.quantity " +
                    "       from ebidding_bsr_service.bidding_package_item bpi " +
                    "       join ebidding_bsr_service.purchase_requisition_item pri " +
                    "       on bpi.pr_item_id = pri.id " +
                    "       where bpi.status = 1 " +
                    "       and pri.purchase_requisition_id in (:prIds) " +
                    "       group by pri.id, pri.quantity " +
                    "   ) p " +
                    ") p1 " +
                    "on p1.id = puri.id " +
                    "join ebidding_bsr_service.purchase_requisition pr on puri.purchase_requisition_id = pr.id " +
                    "where pr.company_id = :companyId " +
                    "and pr.id in (:prIds) " +
                    "and pr.status = 1) r where r.remain_quantity > 0"
            , nativeQuery = true)
    Page<PurchaseRequisitionItem> findAvailablePrItem(@Param("companyId") Long companyId,
                                                           @Param("prIds") Set<String> prIds, Pageable pageable);
}
