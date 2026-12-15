package com.xdp.repository;

import com.xdp.lib.repo.BaseRepo;
import com.xdp.model.ActionHistory;
import com.xdp.model.Invoice;
import org.apache.ibatis.annotations.Param;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

@Repository
public interface InvoiceRepository extends BaseRepo<Invoice, Long> {
    long countByCompanyId(Long companyId);
    @Query(value = "SELECT COUNT(*) FROM {h-schema}invoice WHERE company_id = :companyId", nativeQuery = true)
    long countByCompanyIdIncludeDeleted(@Param("companyId") Long companyId);
    boolean existsByInvoiceCodeAndCompanyId(String invoiceCode, Long companyId);
    List<Invoice> findByPurchaseOrderCodeIn(List<String> purchaseOrderCodes);
//    @Query(value = "select pr " +
//            "from Invoice as pr " +
//            "where pr.companyId = :companyId " +
//            "  and (" +
//            "  (lower(pr.invoiceCode) like concat('%', lower(:filter), '%') or COALESCE(:filter, '#') = '#') " +
//            "  ) " +
//            " order by pr.createDate desc")
//    Page<Invoice> search(@Param("companyId") Long companyId,
//                         @Param("filter") String filter,
//                         Pageable pageable);

    List<Invoice> findAllByCompanyId(Long companyId);

    List<Invoice> findAllByPaymentInforId(Long paymentInforId);
    @Query("""
    SELECT iv
    FROM Invoice iv
    WHERE iv.companyId = :companyId
      AND iv.paymentInforId = :paymentInforId
      AND iv.state = :state
      AND (
          iv.createBy IN (:userIds)
          OR COALESCE(:full, 0) = 1)
      or (:follow = 1 and :purchaseOrderCode is not null and iv.purchaseOrderCode in (:purchaseOrderCode))
    ORDER BY iv.createDate DESC
""")
    List<Invoice> findAllByCompanyIdAndPaymentInforId(
            @Param("companyId") Long companyId,
            @Param("paymentInforId") Long paymentInforId,
            @Param("state") String state,
            @Param("userIds") List<String> userIds,
            @Param("full") Integer full,
            @Param("follow") Integer follow,
            @Param("purchaseOrderCode") List<String> purchaseOrderCode
    );
    @Query("""
    SELECT iv
    FROM Invoice iv
    WHERE iv.companyId = :companyId
      AND iv.paymentInforId = :paymentInforId
      AND iv.state = COALESCE(:state, iv.state)
      AND (
          iv.createBy IN (:userIds)
          OR COALESCE(:full, 0) = 1
          OR :follow = 1
      )
    ORDER BY iv.createDate DESC
""")
    List<Invoice> findAllByCompanyIdAndPaymentInforIds(
            @Param("companyId") Long companyId,
            @Param("paymentInforId") Long paymentInforId,
            @Param("state") String state,
            @Param("userIds") List<String> userIds,
            @Param("full") Integer full,
            @Param("follow") Integer follow
    );

    List<Invoice> findAllByPaymentInforIdAndState(Long paymentInforId, String state);
    @Query("""
    SELECT i.invoiceCode
    FROM Invoice i
    JOIN PurchaseOrder po ON i.purchaseOrderCode = po.purchaseOrderCode
    JOIN BiddingPackage bd ON po.referenceItemId = bd.id
    WHERE bd.companyId = :companyId
      AND bd.code IN :biddingPackageCodes
    ORDER BY i.createDate DESC
""")
    List<String> findInvoiceCodesByBiddingPackageCodes(
            @Param("companyId") Long companyId,
            @Param("biddingPackageCodes") List<String> biddingPackageCodes
    );
    @Query("""
    SELECT i.id
    FROM Invoice i
    JOIN PurchaseOrder po ON i.purchaseOrderCode = po.purchaseOrderCode
    JOIN BiddingPackage bd ON po.referenceItemId = bd.id
    WHERE bd.companyId = :companyId
      AND bd.code IN :biddingPackageCodes
    ORDER BY i.createDate DESC
""")
    List<Long> findInvoiceIdByBiddingPackageCodes(
            @Param("companyId") Long companyId,
            @Param("biddingPackageCodes") List<String> biddingPackageCodes
    );


    List<Invoice> findAllByVendorIdAndCompanyId(String vendorId, Long companyId);
    @Query("""
    SELECT DISTINCT iv
    FROM Invoice iv
    LEFT JOIN PurchaseOrder po ON iv.purchaseOrderCode = po.purchaseOrderCode
    LEFT JOIN BiddingPackage bd ON po.referenceItemId = bd.id
    WHERE iv.companyId = :companyId
      AND iv.vendorId = :vendorId
      AND iv.state = :state
      AND (
            (iv.createBy IN (:userIds) OR COALESCE(:full, 0) = 1)
            OR (:follow = 1 AND :purchaseOrderCode IS NOT NULL AND iv.purchaseOrderCode IN (:purchaseOrderCode))
          )
  
    ORDER BY iv.createDate DESC
""")
    List<Invoice> findAllByVendorIdAndCompanyIdAndState(
            @Param("companyId") Long companyId,
            @Param("vendorId") String vendorId,
            @Param("state") String state,
            @Param("userIds") List<String> userIds,
            @Param("full") Integer full,
            @Param("follow") int follow,
            @Param("purchaseOrderCode") List<String> purchaseOrderCode
    );


    @Query("SELECT iv " +
            "FROM Invoice iv " +
            "left join Share s " +
            "on s.status = 1 and ((str(iv.id) = s.refId and s.refType = 'Invoice') " +
            "or (iv.purchaseOrderCode = s.refId and s.refType = 'Invoice' and :follow = 1)) " +
            "WHERE iv.companyId = :companyId " +
            "and ((lower(iv.invoiceCode) like concat('%', lower(:query), '%') or COALESCE(:query, '#') = '#')) " +
            "and (iv.contractId in (:contractId) or COALESCE(:contractId, '#') = '#') " +
            "and (iv.createBy in (:createdByIds) or COALESCE(:createdByIds, '#') = '#') " +
            "and (iv.purchaseRequisitionId in (:purchaseRequisitionId) or COALESCE(:purchaseRequisitionId, '#') = '#') " +
            "and (iv.currencyCode in (:currencyCode) or COALESCE(:currencyCode, '#') = '#') " +
            "and (iv.vendorId in (:vendorId) or COALESCE(:vendorId, '#') = '#') " +
            "  and (:fromEmpty = 1 or iv.issueDate >= :from) " +
            "  and (:toEmpty = 1 or iv.issueDate <= :to) " +
            " and (coalesce(:fromDueDate, null) is null or iv.createDate >= :fromDueDate)" +
            " and (coalesce(:toDueDate, null) is null or iv.createDate <= :toDueDate)" +
            "and (iv.state in (:state) or COALESCE(:state, '#') = '#') " +
            "and (:sectorFilter = 0 or exists (select 1 from InvoiceItem ivi where ivi.invoiceId = iv.id " +
            "     and ivi.shoppingSectorId in :sectorIds)) " +
            "  and ((s.grantType = 'User' and s.grantId in (:userIds)) " +
            "       or (s.grantType = 'Group' and s.grantId in (:groups)) " +
            "       or (s.grantType = 'Org' and s.grantId like concat('/', :orgId, '/')) " +
            "      or iv.createBy in (:userIds) or COALESCE(:full, 0) = 1) " +
            "or (:follow = 1 and :purchaseOrderCode is not null and iv.purchaseOrderCode in (:purchaseOrderCode)) " +
            "order by iv.createDate desc ")
    Page<Invoice> search(@Param("companyId") Long companyId,
                         @Param("query") String query,
                         @Param("from") Instant from,
                         @Param("fromEmpty") Integer fromEmpty,
                         @Param("to") Instant to,
                         @Param("toEmpty") Integer toEmpty,
                         @Param("fromDueDate") Instant fromDueDate,
                         @Param("toDueDate") Instant toDueDate,
                         @Param("contractId") List<String> contractId,
                         @Param("createdByIds") List<String> createdByIds,
                         @Param("purchaseRequisitionId") List<String> purchaseRequisitionId,
                         @Param("currencyCode") List<String> currencyCode,
                         @Param("vendorId") List<String> vendorId,
                         @Param("state") List<String> state,
                         @Param("sectorFilter") Integer sectorFilter,
                         @Param("sectorIds") java.util.Collection<Long> sectorIds,
                         @Param("full")Integer full,
                         @Param("userIds")List<String> userIds,
                         @Param("groups")List<String> groups,
                         @Param("follow")Integer  follow,
                         @Param("orgId")String orgId,
                         @Param("purchaseOrderCode")List<String> purchaseOrderCode,
                         Pageable pageable);
    boolean existsByInvoiceCodeAndIdNot(String invoiceCode, Long id);

    Optional<Invoice> findByCompanyIdAndStatusAndId(Long cid, Integer activeStatus, long processInstanceId);
}
