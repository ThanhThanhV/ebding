package com.xdp.repository;

import com.xdp.lib.repo.BaseRepo;
import com.xdp.model.SupplierQuotation;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

@Repository
public interface SupplierQuotationRepository extends BaseRepo<SupplierQuotation, Long> {

    Optional<SupplierQuotation> findByIdAndCompanyId(Long id, Long companyId);

    Optional<SupplierQuotation> findByCompanyIdAndStatusAndId(
            Long companyId, Integer status, Long processInstanceId);

    boolean existsByQuotationCodeAndCompanyId(String quotationCode, Long companyId);

    /**
     * Mã NCC của eBidding sang id vendor MDM. ebidding_md vendor.new_id là khoá chính bên MDM,
     * NCC chưa đồng bộ thì null. Không match bằng code được: 1 mã eBidding có thể ứng nhiều
     * vendor MDM trùng code (NCC-00003 khớp 3 bản ghi).
     */
    @Query(value = """
            SELECT v.new_id
            FROM ebidding_md_service_v2.vendor v
            WHERE v.company_id = :companyId
              AND v.code = :vendorCode
              AND v.status <> 0
              AND v.new_id IS NOT NULL
            LIMIT 1
            """, nativeQuery = true)
    Long findMdmVendorIdByCode(@Param("companyId") Long companyId, @Param("vendorCode") String vendorCode);

    /** Báo giá theo gói + trạng thái (hồ sơ chào giá chỉ định lấy các báo giá đã phê duyệt). */
    List<SupplierQuotation> findAllByCompanyIdAndBiddingPackageCodeAndStateAndStatus(
            Long companyId, String biddingPackageCode, String state, Integer status);

    @Query("SELECT COALESCE(MAX(q.quoteVersion), 0) FROM SupplierQuotation q " +
           "WHERE q.companyId = :companyId AND q.biddingPackageCode = :biddingPackageCode AND q.vendorCode = :vendorCode AND q.status <> 0")
    Integer findMaxVersion(@Param("companyId") Long companyId,
                           @Param("biddingPackageCode") String biddingPackageCode,
                           @Param("vendorCode") String vendorCode);

    /**
     * Báo giá của (gói mua sắm + NCC), phiên bản mới nhất trước.
     * PO không lưu lại id báo giá nguồn nên phải suy lại bằng cặp này (ORG-TASK-001678).
     */
    @Query("SELECT q FROM SupplierQuotation q WHERE q.status <> 0 AND q.companyId = :companyId " +
           "AND q.biddingPackageCode = :biddingPackageCode AND q.vendorCode = :vendorCode " +
           "ORDER BY q.quoteVersion DESC NULLS LAST, q.createDate DESC")
    List<SupplierQuotation> findLatestByPackageAndVendor(@Param("companyId") Long companyId,
                                                         @Param("biddingPackageCode") String biddingPackageCode,
                                                         @Param("vendorCode") String vendorCode);

    @Query("SELECT q FROM SupplierQuotation q WHERE q.status <> 0 AND q.companyId = :companyId " +
           "AND ((lower(q.quotationCode) like concat('%', lower(:query), '%') or COALESCE(:query, '#') = '#') " +
           "  OR (lower(q.title) like concat('%', lower(:query), '%') or COALESCE(:query, '#') = '#')) " +
           "AND (:states IS NULL OR q.state IN :states) " +
           "AND (lower(q.vendorCode) = lower(:vendorCode) or COALESCE(:vendorCode, '#') = '#') " +
           "AND (:createdBys IS NULL OR q.createBy IN :createdBys) " +
           "AND (q.createDate >= :fromDate or coalesce(:fromDate, q.createDate) = q.createDate) " +
           "AND (q.createDate <= :toDate or coalesce(:toDate, q.createDate) = q.createDate) " +
           "AND (:sectorFilter = 0 OR EXISTS (SELECT 1 FROM SupplierQuotationItem i WHERE i.companyId = q.companyId " +
           "     AND i.quotationCode = q.quotationCode AND i.shoppingSectorId IN :sectorIds)) " +
           "ORDER BY q.createDate DESC")
    Page<SupplierQuotation> filter(@Param("companyId") Long companyId,
                                   @Param("query") String query,
                                   @Param("states") List<String> states,
                                   @Param("vendorCode") String vendorCode,
                                   @Param("createdBys") List<String> createdBys,
                                   @Param("fromDate") Instant fromDate,
                                   @Param("toDate") Instant toDate,
                                   @Param("sectorFilter") Integer sectorFilter,
                                   @Param("sectorIds") java.util.Collection<Long> sectorIds,
                                   Pageable pageable);
}
