package com.xdp.repository;

import com.xdp.lib.repo.BaseRepo;
import com.xdp.model.PurchaseOrder;
import org.apache.ibatis.annotations.Param;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

@Repository
public interface PurchaseOrderRepository extends BaseRepo<PurchaseOrder, Long> {
    boolean existsByPurchaseOrderCodeAndCompanyId(String purchaseOrderCode, Long companyId);
    long countByCompanyId(Long companyId);

    Optional<PurchaseOrder> findByIdAndCompanyId(Long id, Long companyId);
    List<PurchaseOrder> findByIdAndCompanyIdAndReferenceItemIdIn(Long id, Long companyId, List<String> referenceItemId);
    @Query("""
    SELECT po.purchaseOrderCode
    FROM PurchaseOrder po
    WHERE po.companyId = :companyId
      AND po.id = :id
       AND (
           COALESCE(:referenceItemIds, NULL) IS NOT NULL 
           AND po.referenceItemId IN (:referenceItemIds)
      )
""")
    List<String> findPurchaseOrderCodesByCompanyIdAndIdAndReferenceItemIds(
            @Param("companyId") Long companyId,
            @Param("id") Long id,
            @Param("referenceItemIds") List<String> referenceItemIds
    );

    Optional<PurchaseOrder> findByPurchaseOrderCodeAndCompanyIdAndStatus(String code, Long companyId, Integer status);

    @Query(value = "select pr from PurchaseOrder as pr \n" +
            "left join Share s " +
            "on s.status = 1 and ((str(pr.id) = s.refId and s.refType = 'PurchaseOrder') " +
            "or (pr.purchaseOrderCode = s.refId and s.refType = 'PurchaseOrder' and :follow = 1)) " +
            "where pr.companyId = :companyId \n" +
            "and (\n" +
            "  (lower(pr.purchaseOrderCode) like concat('%', lower(:filter), '%') or COALESCE(:filter, '#') = '#') \n" +
            "  or \n" +
            "  (lower(pr.purchaseOrderName) like concat('%', lower(:filter), '%') or COALESCE(:filter, '#') = '#')\n" +
            ") \n" +
           "and (pr.createBy in (:createdByIds) or COALESCE(:createdByIds, '#') = '#')"+
            "and (pr.vendorCode in (:vendorCodeList) or COALESCE(:vendorCodeList, '#') = '#')"+
            "  and (pr.createDate >= :fromDueDate or COALESCE(:fromDueDate, '1970-01-01 17:01:14.0000000') = '1970-01-01 17:01:14.0000000') " +
            "  and (pr.createDate <= :toDueDate or COALESCE(:toDueDate, '1970-01-01 17:01:14.0000000') = '1970-01-01 17:01:14.0000000') " +            "  and ((s.grantType = 'User' and s.grantId in (:userIds)) " +
            "       or (s.grantType = 'Group' and s.grantId in (:groups)) " +
            "       or (s.grantType = 'Org' and s.grantId like concat('/', :orgId, '/')) " +
            "      or pr.createBy in (:userIds) or COALESCE(:full, 0) = 1) " +
            "or (:follow = 1 and :referenceItemId is not null and pr.referenceItemId in (:referenceItemId)) " +
            "order by pr.createDate desc\n")
    Page<PurchaseOrder> search(@Param("companyId") Long companyId,
                                 @Param("filter") String filter,
                               @Param("createdByIds") List<String> createdByIds,
                               @Param("vendorCodeList") List<String> vendorCodeList,
                               @Param("fromDueDate") Instant fromDueDate,
                               @Param("toDueDate") Instant toDueDate,
                               @Param("full")Integer full,
                               @Param("userIds")List<String> userIds,
                               @Param("groups")List<String> groups,
                               @Param("follow")Integer  follow,
                               @Param("orgId")String orgId,
                                 @Param("referenceItemId")List<String> referenceItemId,
                                 Pageable pageable);

    @Query("select count(id) from PurchaseOrder where companyId = :companyId and status is not null")
    long countAllByCompanyId(Long companyId);

    Optional<PurchaseOrder> findByCompanyIdAndStatusAndProcessInstanceId(Long companyId, Integer status, Long processInstancId);

    List<PurchaseOrder> findAllByCompanyIdAndStatus(Long companId, Integer status);

    @Query("SELECT po FROM PurchaseOrder po " +
            "WHERE po.companyId = :companyId " +
            "AND po.vendorCode = :vendorCode " +
            "AND po.status = :status " +
            "AND po.poState = :poState " +
            "ORDER BY po.createDate DESC")
    List<PurchaseOrder> findByCompanyIdAndVendorCodeAndStatus(
            @Param("companyId") Long companyId,
            @Param("vendorCode") String vendorCode,
            @Param("status") Integer status,
            @Param("poState") String poState
            );
    @Query("""
    SELECT po.purchaseOrderCode
    FROM PurchaseOrder po
    WHERE po.companyId = :companyId
      AND po.referenceItemId IN (:biddingPackageIds)
    ORDER BY po.createDate DESC
""")
    List<String> findCodesByConditions(
            @Param("companyId") Long companyId,
            @Param("biddingPackageIds") List<String> biddingPackageIds
    );

    @Query("""
    SELECT po.purchaseOrderCode
    FROM PurchaseOrder po
    JOIN BiddingPackage bd ON po.referenceItemId = bd.id
    WHERE po.companyId = :companyId
      AND bd.status = 1
      AND (bd.code IN :codes OR COALESCE(:codes, '#') = '#')
    ORDER BY po.createDate DESC
""")
    List<String> findPurchaseOrderCodesByBiddingPackageCodes(
            @Param("companyId") Long companyId,
            @Param("codes") List<String> codes
    );

    @Query(value = """
    select po.id as poId, -- (id purchase_order)
    po.purchase_order_code, -- (code purchase_order)
    po.object_type,
    bp.id as bpId, -- (id bidding_package)
    pr.id as prId, -- (id purchase_requisition)
    pr.pr_code,
    vsp.id as vspId, -- (id vendor_selection_plan)
    do2.id as doId, -- (id delivery_order)
    do2.code as doCode
    from ebidding_service_v2.purchase_order po
    inner join ebidding_service_v2.bidding_package bp on po.reference_item_id = bp.id
    inner join ebidding_service_v2.bidding_package_item bpi on bp.code = bpi.bidding_package_code
    inner join ebidding_service_v2.procurement_request pr on pr.pr_code = bpi.division_ref_no
    inner join ebidding_service_v2.vendor_selection_plan vsp on vsp.bidding_package_code = bp.code
    left join ebidding_service_v2.delivery_order do2 on do2.reference_object_id = po.id
    where po.company_id = :companyId and po.purchase_order_code = :code
    """, nativeQuery = true)
    List<Object[]> findAllByObjectTypeUNDER(Long companyId, String code);

    @Query(value = """
    select po.id as poId, -- (id purchase_order)
    po.purchase_order_code, -- (code purchase_order)
    po.object_type,  -- (object_type purchase_order)
    c.id as cId, -- (id contract)
    c.contract_number, -- (code contract)
    bp.id as bpId, -- (id bidding_package)
    bp.code as bpCode,  -- (code bidding_package)
    pr.id as prId,  -- (id procurement_request)
    pr.pr_code,  -- (code procurement_request)
    vsp.id as vspId, -- (id vendor_selection_plan)
    avsp.id as avspId,  -- (id aprraisal_vendor_selection_plan)
    bd.id as bdId,  -- (id bidding_document)
    abd.id as abdId,  -- (id appraisal_bidding_document)
    ncr.id as ncrId,  -- (id negotiation_contract_report)
    ncr.report_number,  -- (code negotiation_contract_report)
    br.id as brId,  -- (id bidding_report)
    br.code as brCode, -- (code bidding_report)
    do2.id as doId,  -- (id delivery_order)
    do2.code as doCode,  -- (code delivery_order)
    dar.id as darId     -- (id document_appraisal_report)
    from ebidding_service_v2.purchase_order po
    inner join ebidding_service_v2.contract c on c.id = CAST(po.reference_item_id AS bigint)
    inner join ebidding_service_v2.bidding_package bp on c.bidding_package_code = bp.code
    inner join ebidding_service_v2.bidding_package_item bpi on bp.code = bpi.bidding_package_code
    inner join ebidding_service_v2.procurement_request pr on pr.pr_code = bpi.division_ref_no
    inner join ebidding_service_v2.vendor_selection_plan vsp on vsp.bidding_package_code = bp.code
    inner join ebidding_service_v2.negotiation_contract_report ncr on ncr.bidding_code = bp.code
    inner join ebidding_service_v2.bidding_report br on br.bidding_package_code = bp.code
    left join ebidding_service_v2.aprraisal_vendor_selection_plan avsp on avsp.vendor_selection_plan_id = vsp.id
    left join ebidding_service_v2.bidding_document bd on bd.bidding_code = bp.code
    left join ebidding_service_v2.appraisal_bidding_document abd on abd.bidding_document_id = bd.id
    left join ebidding_service_v2.document_appraisal_report dar on dar.bidding_package_code = bp.code
    left join ebidding_service_v2.delivery_order do2 on do2.reference_object_id = po.id
    where po.company_id = :companyId and po.purchase_order_code = :code
    """, nativeQuery = true)
    List<Object[]> findAllByObjectTypeCONTRACT(Long companyId, String code);

    PurchaseOrder findByPurchaseOrderCodeAndCompanyId(String code, Long companyId);

}
