package com.xdp.repository;

import com.xdp.lib.repo.BaseRepo;
import com.xdp.model.PurchaseOrder;
import org.apache.ibatis.annotations.Param;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PurchaseOrderRepository extends BaseRepo<PurchaseOrder, Long> {
    boolean existsByPurchaseOrderCodeAndCompanyId(String purchaseOrderCode, Long companyId);
    long countByCompanyId(Long companyId);

    Optional<PurchaseOrder> findByIdAndCompanyId(Long id, Long companyId);
    Optional<PurchaseOrder> findByPurchaseOrderCodeAndCompanyIdAndStatus(String code, Long companyId, Integer status);

    @Query(value = "select pr from PurchaseOrder as pr \n" +
            "where pr.companyId = :companyId \n" +
            "and (\n" +
            "  (lower(pr.purchaseOrderCode) like concat('%', lower(:filter), '%') or COALESCE(:filter, '#') = '#') \n" +
            "  or \n" +
            "  (lower(pr.purchaseOrderName) like concat('%', lower(:filter), '%') or COALESCE(:filter, '#') = '#')\n" +
            ") \n" +
            "order by pr.createDate desc\n")
    Page<PurchaseOrder> search(@Param("companyId") Long companyId,
                                 @Param("filter") String filter,
                                 Pageable pageable);

    @Query("select count(id) from PurchaseOrder where companyId = :companyId and status is not null")
    long countAllByCompanyId(Long companyId);

    Optional<PurchaseOrder> findByCompanyIdAndStatusAndProcessInstanceId(Long companyId, Integer status, Long processInstancId);

    List<PurchaseOrder> findAllByCompanyIdAndStatus(Long companId, Integer status);

    @Query("SELECT po FROM PurchaseOrder po " +
            "WHERE po.companyId = :companyId " +
            "AND po.vendorCode = :vendorCode " +
            "AND po.status = :status " +
            "ORDER BY po.createDate DESC")
    List<PurchaseOrder> findByCompanyIdAndVendorCodeAndStatus(
            @Param("companyId") Long companyId,
            @Param("vendorCode") String vendorCode,
            @Param("status") Integer status);

    @Query(value = """
    select po.id as poId, -- (id purchase_order)
    po.purchase_order_code, -- (code purchase_order)
    po.object_type,
    bp.id as bpId, -- (id bidding_package)
    pr.id as prId, -- (id purchase_requisition)
    pr.pr_number,
    vsp.id as vspId, -- (id vendor_selection_plan)
    do2.id as doId, -- (id delivery_order)
    do2.code as doCode
    from nspace.ebidding_service_v2.purchase_order po
    inner join nspace.ebidding_service_v2.bidding_package bp on po.reference_item_id = bp.id
    inner join nspace.ebidding_service_v2.bidding_package_item bpi on bp.code = bpi.bidding_package_code
    inner join nspace.ebidding_service_v2.purchase_requisition_item pri on pri.id = bpi.pr_item_id
    inner join nspace.ebidding_service_v2.purchase_requisition pr on pr.id = pri.purchase_requisition_id
    inner join nspace.ebidding_service_v2.vendor_selection_plan vsp on vsp.bidding_package_code = bp.code
    left join nspace.ebidding_service_v2.delivery_order do2 on do2.reference_object_id = po.id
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
    pr.id as prId,  -- (id purchase_requisition)
    pr.pr_number,  -- (code purchase_requisition)
    vsp.id as vspId, -- (id vendor_selection_plan)
    avsp.id as avspId,  -- (id aprraisal_vendor_selection_plan)
    bd.id as bdId,  -- (id bidding_document)
    abd.id as abdId,  -- (id appraisal_bidding_document)
    efv.id as efvId,  -- (id evaluation_form_v2)
    efv.code as efvCode,  -- (code evaluation_form_v2)
    ncr.id as ncrId,  -- (id negotiation_contract_report)
    ncr.report_number,  -- (code negotiation_contract_report)
    br.id as brId,  -- (id bidding_report)
    br.code as brCode, -- (code bidding_report)
    do2.id as doId,  -- (id delivery_order)
    do2.code as doCode  -- (code delivery_order)
    from nspace.ebidding_service_v2.purchase_order po
    inner join nspace.ebidding_service_v2.contract c on c.id = CAST(po.reference_item_id AS bigint)
    inner join nspace.ebidding_service_v2.bidding_package bp on c.bidding_package_code = bp.code
    inner join nspace.ebidding_service_v2.bidding_package_item bpi on bp.code = bpi.bidding_package_code
    inner join nspace.ebidding_service_v2.purchase_requisition_item pri on pri.id = bpi.pr_item_id\s
    inner join nspace.ebidding_service_v2.purchase_requisition pr on pr.id = pri.purchase_requisition_id
    inner join nspace.ebidding_service_v2.vendor_selection_plan vsp on vsp.bidding_package_code = bp.code
    inner join nspace.ebidding_service_v2.negotiation_contract_report ncr on ncr.bidding_code = bp.code
    inner join nspace.ebidding_service_v2.bidding_report br on br.bidding_package_code = bp.code
    left join nspace.ebidding_service_v2.aprraisal_vendor_selection_plan avsp on avsp.vendor_selection_plan_id = vsp.id
    left join nspace.ebidding_service_v2.bidding_document bd on bd.bidding_code = bp.code
    left join nspace.ebidding_service_v2.appraisal_bidding_document abd on abd.bidding_document_id = bd.id
    left join nspace.ebidding_service_v2.evaluation_form_v2 efv on efv.ref_id = bd.id
    left join nspace.ebidding_service_v2.delivery_order do2 on do2.reference_object_id = po.id
    where po.company_id = :companyId and po.purchase_order_code = :code
    """, nativeQuery = true)
    List<Object[]> findAllByObjectTypeCONTRACT(Long companyId, String code);

    PurchaseOrder findByPurchaseOrderCodeAndCompanyId(String code, Long companyId);

}
