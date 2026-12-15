package com.xdp.repository;

import com.xdp.lib.repo.BaseRepo;
import com.xdp.model.CompetitiveQuotation;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

@Repository
public interface CompetitiveQuotationRepository extends BaseRepo<CompetitiveQuotation, Long> {

    Optional<CompetitiveQuotation> findByIdAndCompanyId(Long id, Long companyId);

    Optional<CompetitiveQuotation> findByCompanyIdAndStatusAndId(
            Long companyId, Integer status, Long processInstanceId);

    boolean existsByQuotationCodeAndCompanyId(String quotationCode, Long companyId);

    List<CompetitiveQuotation> findAllByCompanyIdAndBiddingPackageCodeAndStatusNot(Long companyId, String biddingPackageCode, Integer status);

    @Query("SELECT COALESCE(MAX(q.quoteVersion), 0) FROM CompetitiveQuotation q " +
           "WHERE q.companyId = :companyId AND q.biddingPackageCode = :biddingPackageCode AND q.vendorCode = :vendorCode AND q.status <> 0")
    Integer findMaxVersion(@Param("companyId") Long companyId,
                           @Param("biddingPackageCode") String biddingPackageCode,
                           @Param("vendorCode") String vendorCode);

    @Query("SELECT q FROM CompetitiveQuotation q WHERE q.status <> 0 AND q.companyId = :companyId " +
           "AND ((lower(q.quotationCode) like concat('%', lower(:query), '%') or COALESCE(:query, '#') = '#') " +
           "  OR (lower(q.title) like concat('%', lower(:query), '%') or COALESCE(:query, '#') = '#')) " +
           "AND (:states IS NULL OR q.state IN :states) " +
           "AND (lower(q.vendorCode) = lower(:vendorCode) or COALESCE(:vendorCode, '#') = '#') " +
           "AND (lower(q.biddingPackageCode) = lower(:biddingPackageCode) or COALESCE(:biddingPackageCode, '#') = '#') " +
           "AND (:createdBys IS NULL OR q.createBy IN :createdBys) " +
           "AND (q.createDate >= :fromDate or coalesce(:fromDate, q.createDate) = q.createDate) " +
           "AND (q.createDate <= :toDate or coalesce(:toDate, q.createDate) = q.createDate) " +
           "AND (:sectorFilter = 0 OR EXISTS (SELECT 1 FROM CompetitiveQuotationItem i WHERE i.companyId = q.companyId " +
           "     AND i.quotationCode = q.quotationCode AND i.shoppingSectorId IN :sectorIds)) " +
           "ORDER BY q.createDate DESC")
    Page<CompetitiveQuotation> filter(@Param("companyId") Long companyId,
                                      @Param("query") String query,
                                      @Param("states") List<String> states,
                                      @Param("vendorCode") String vendorCode,
                                      @Param("biddingPackageCode") String biddingPackageCode,
                                      @Param("createdBys") List<String> createdBys,
                                      @Param("fromDate") Instant fromDate,
                                      @Param("toDate") Instant toDate,
                                      @Param("sectorFilter") Integer sectorFilter,
                                      @Param("sectorIds") java.util.Collection<Long> sectorIds,
                                      Pageable pageable);
}
