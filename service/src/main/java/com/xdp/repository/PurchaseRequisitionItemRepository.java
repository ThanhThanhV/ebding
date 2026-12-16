package com.xdp.repository;

import com.xdp.dto.PurchaseRequisitionItemInterface;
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
    @Query(value = "select bpi " +
            "from PurchaseRequisitionItem bpi " +
            "where bpi.companyId = :companyId " +
            "and bpi.purchaseRequisitionId = :purchaseRequisitionId " +
            "and bpi.status = :status " +
            "ORDER BY bpi.itemNumber " +
            "")
    Page<PurchaseRequisitionItem> findByCompanyIdAndPurchaseRequisitionIdAndStatusOrderByItemNumberAsc
            (Long companyId, String purchaseRequisitionId, Integer status, Pageable pageable);
    List<PurchaseRequisitionItem> findByCompanyIdAndPurchaseRequisitionIdAndStatusOrderByItemNumberAsc(Long companyId, String purchaseRequisitionId, Integer status);


    List<PurchaseRequisitionItem> findByCompanyIdAndPurchaseRequisitionIdAndItemNumberIn
            (Long companyId, String purchaseRequisitionId, List<String> itemNumbers);

    List<PurchaseRequisitionItem> findByCompanyIdAndPurchaseRequisitionId(Long companyId, String purchaseRequisitionId);

    Page<PurchaseRequisitionItem> findByCompanyIdAndPurchaseRequisitionIdInAndStatus
            (Long companyId, Set<String> purchaseRequisitionIds, Integer status, Pageable pageable);

    @Query(value = "select r.id as id, r.purchase_requisition_id as purchaseRequisitionId, r.company_id as companyId, r.pr_number as prNumber, r.material_code as materialCode, " +
            "r.shopping_sector_id as shoppingSectorId, r.material_name as materialName, r.part_number as partNumber, r.manufacturer, r.specifications, " +
            "r.remain_quantity as quantity, r.unit, r.valuation_price as valuationPrice, r.currency_code as currencyCode, r.tax_amount as taxAmount, " +
            "r.total_amount as totalAmount, r.equivalent_manufacturer as equivalentManufacturer, r.purpose, " +
            "r.remark, r.price_per_unit as pricePerUnit, r.pre_tax_amount as preTaxAmount, " +
            "r.per_unit as perUnit, r.item_number as itemNumber, r.division_ref_no as divisionRefNo, r.status, " +
            "r.create_by as createBy, r.create_date as createDate, r.update_by as updateBy, r.modified_date as modifiedDate, r.version, r.ref_id as refId " +
            "from (select COALESCE(p1.remain_quantity, puri.quantity) as remain_quantity, puri.* " +
            "from {h-schema}purchase_requisition_item puri " +
            "left join ( " +
            "   SELECT *, CAST((quantity - used_quantity) AS DECIMAL(19,3)) as remain_quantity from ( " +
            "       SELECT pri.id, sum(bpi.quantity) as used_quantity, pri.quantity " +
            "       from {h-schema}bidding_package_item bpi " +
            "       join {h-schema}purchase_requisition_item pri " +
            "       on bpi.pr_item_id = pri.id " +
            "       where bpi.status = 1 " +
            "       and (bpi.state = 'NORMAL' or bpi.state is null ) " +
            "       and pri.purchase_requisition_id in (:prIds) " +
            "       group by pri.id, pri.quantity " +
            "   ) p " +
            ") p1 " +
            "on p1.id = puri.id " +
            "join {h-schema}purchase_requisition pr on puri.purchase_requisition_id = pr.id " +
            "where pr.company_id = :companyId " +
            "and pr.id in (:prIds) " +
            "and puri.status = 1 " +
            "and (puri.id in (:prItemIds) or COALESCE(:prItemIds, '#') = '#') " +
//            "and (puri.id not in (:ignoreIds) or COALESCE(:ignoreIds, '#') = '#') " +
            "and (((lower(puri.material_code)) like concat('%', lower(:query), '%') or COALESCE(:query, '#') = '#') " +
            "or (lower(puri.material_name) like concat('%', lower(:query), '%') or COALESCE(:query, '#') = '#'))" +
            "and pr.status = 1) r where r.remain_quantity > 0",

            countQuery = "select count(*) " +
                    "from (select COALESCE(p1.remain_quantity, puri.quantity) as remain_quantity, puri.* " +
                    "from {h-schema}purchase_requisition_item puri " +
                    "left join ( " +
                    "   SELECT *, CAST((quantity - used_quantity) AS DECIMAL(19,3)) as remain_quantity from ( " +
                    "       SELECT pri.id, sum(bpi.quantity) as used_quantity, pri.quantity " +
                    "       from {h-schema}bidding_package_item bpi " +
                    "       join {h-schema}purchase_requisition_item pri " +
                    "       on bpi.pr_item_id = pri.id " +
                    "       where bpi.status = 1 " +
                    "       and (bpi.state = 'NORMAL' or bpi.state is null ) " +
                    "       and pri.purchase_requisition_id in (:prIds) " +
                    "       group by pri.id, pri.quantity " +
                    "   ) p " +
                    ") p1 " +
                    "on p1.id = puri.id " +
                    "join {h-schema}purchase_requisition pr on puri.purchase_requisition_id = pr.id " +
                    "where pr.company_id = :companyId " +
                    "and puri.status = 1 " +
                    "and pr.id in (:prIds) " +
                    "and (puri.id in (:prItemIds) or COALESCE(:prItemIds, '#') = '#') " +
//                    "and (puri.id not in (:ignoreIds) or COALESCE(:ignoreIds, '#') = '#') " +
                    "and (((lower(puri.material_code)) like concat('%', lower(:query), '%') or COALESCE(:query, '#') = '#') " +
                    "or (lower(puri.material_name) like concat('%', lower(:query), '%') or COALESCE(:query, '#') = '#'))" +
                    "and pr.status = 1) r where r.remain_quantity > 0",
            nativeQuery = true)

    Page<PurchaseRequisitionItemInterface> findAvailablePrItem(@Param("companyId") Long companyId,
                                                               @Param("prIds") Set<String> prIds,
                                                               @Param("prItemIds") Set<String> prItemIds,
//                                                               @Param("ignoreIds") Set<String> ignoreIds,
                                                               @Param("query") String query,
                                                               Pageable pageable);


    @Query(value = "select r.id as id, r.purchase_requisition_id as purchaseRequisitionId, r.company_id as companyId, r.pr_number as prNumber, " +
            "r.material_code as materialCode, r.shopping_sector_id as shoppingSectorId, r.material_name as materialName, r.part_number as partNumber, r.manufacturer, r.specifications, " +
            "r.remain_quantity as quantity, r.unit, r.valuation_price as valuationPrice, r.currency_code as currencyCode, r.tax_amount as taxAmount, " +
            "r.total_amount as totalAmount, r.equivalent_manufacturer as equivalentManufacturer, r.purpose, " +
            "r.remark, r.price_per_unit as pricePerUnit, r.pre_tax_amount as preTaxAmount, " +
            "r.per_unit as perUnit, r.item_number as itemNumber, r.division_ref_no as divisionRefNo, r.status, " +
            "r.create_by as createBy, r.create_date as createDate, r.update_by as updateBy, r.modified_date as modifiedDate, r.version " +
            "from (select COALESCE(p1.remain_quantity, puri.quantity) as remain_quantity, puri.* " +
            "from {h-schema}purchase_requisition_item puri " +
            "left join ( " +
            "   SELECT *, CAST((quantity - used_quantity) as INTEGER) as remain_quantity from ( " +
            "       SELECT pri.id, sum(bpi.quantity) as used_quantity, pri.quantity " +
            "       from {h-schema}bidding_package_item bpi " +
            "       join {h-schema}purchase_requisition_item pri " +
            "       on bpi.pr_item_id = pri.id " +
            "       where bpi.status = 1 " +
            "       and (bpi.state = 'NORMAL' or bpi.state is null ) " +
            "       and pri.id in (:prItemIds) " +
            "       group by pri.id, pri.quantity " +
            "   ) p " +
            ") p1 " +
            "on p1.id = puri.id " +
            "join {h-schema}purchase_requisition pr on puri.purchase_requisition_id = pr.id " +
            "where pr.company_id = :companyId " +
            "and puri.status = 1 " +
            "and puri.id in (:prItemIds) " +
            "and pr.status = 1) r",
            nativeQuery = true)

    List<PurchaseRequisitionItemInterface> findAvailablePrItemLimit(@Param("companyId") Long companyId,
                                                                    @Param("prItemIds") List<String> prItemIds);


    @Query(value = "" +
            "       SELECT bpi.id, bpi.quantity " +
            "       from PurchaseRequisitionItem bpi " +
            "       where bpi.companyId = :companyId " +
            "       and bpi.id in (:prItemIds) " +
            "")
    List<Object[]> getItemByQuantity(@Param("companyId") Long companyId,
                                     @Param("prItemIds") List<String> prItemIds);
}
