package com.xdp.repository;

import com.xdp.lib.repo.BaseRepo;
import com.xdp.model.RequestForQuotation;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.Set;

@Repository
public interface RequestForQuotationRepository extends BaseRepo<RequestForQuotation, Long> {
    @Query(value = "select rfq " +
            "from RequestForQuotation rfq " +
            "where rfq.companyId = :companyId " +
            "and rfq.prNumber = :prNumber " +
            "and ((lower(rfq.rfqNumber) like concat ('%', lower(:query), '%') or COALESCE(:query, '#') = '#') " +
            "         or (lower(rfq.vendor) like concat ('%', lower(:query), '%') or COALESCE(:query, '#') = '#')" +
            "         or (lower(rfq.vendorFullName) like concat ('%', lower(:query), '%') or COALESCE(:query, '#') = '#')) " +
            "and (rfq.state in (:state) or COALESCE(:state, '#') = '#') " +
            "order by rfq.createDate desc ")
    Page<RequestForQuotation> filter(@Param("companyId") Long companyId, @Param("query") String query, @Param("prNumber") String prNumber,
                                     @Param("state") List<String> state, Pageable pageable);

    @Query(value = "select pr " +
            "from RequestForQuotation as pr " +
            "where (lower(pr.vendor) like concat('%', lower(:vendor), '%') or COALESCE(:vendor, '#') = '#') " +
            "and (:state IS NULL OR pr.state IN :state) " +
            "  and (" +
            "  (lower(pr.divisionRefNo) like concat('%', lower(:filter), '%') or COALESCE(:filter, '#') = '#') " +
            "  or (lower(pr.prNumber) like concat('%', lower(:filter), '%') or COALESCE(:filter, '#') = '#') " +
            "  ) " +
            "order by pr.createDate desc ")
    Page<RequestForQuotation> search(
            @Param("state") List<String> state,
            @Param("filter") String filter,
            @Param("vendor") String vendor,
            Pageable pageable);

    Optional<RequestForQuotation> findByRfqNumber(String rfqNumber);

    Optional<RequestForQuotation> findByCompanyIdAndRfqNumber(Long companyId, String rfqNumber);

    @Query(value = "select rfq " +
            "from RequestForQuotation rfq " +
            "where rfq.vendor = :vendor " +
            "and rfq.state <> 'NEW' " +
            "and ((lower(rfq.rfqNumber) like concat ('%', lower(:query), '%') or COALESCE(:query, '#') = '#') " +
            "         or (lower(rfq.rfqTitle) like concat ('%', lower(:query), '%') or COALESCE(:query, '#') = '#')) " +
            "and (rfq.state in (:state) or COALESCE(:state, '#') = '#') " +
            "order by rfq.createDate desc ")
    Page<RequestForQuotation> filterByVendor(@Param("vendor") String vendor,
                                             @Param("query") String query,
                                             @Param("state") List<String> state,
                                             Pageable pageable);

    Boolean existsByCompanyIdAndRfqNumber(Long companyId, String rfqNumber);

    Optional<RequestForQuotation> findByVendorAndRfqNumber(String vendor, String rfqNumber);

    List<RequestForQuotation> findByCompanyIdAndRfqNumberInAndState(Long companyId, Set<String> rfqNumbers, String state);

    List<RequestForQuotation> findByPrNumber(String prNumber);

    List<RequestForQuotation> findByBiddingPackageId(String packageId);
    List<RequestForQuotation> findByCompanyIdAndBiddingPackageIdAndStatus(Long cid, String packageId, Integer status);

    boolean existsByRfqNumberAndCompanyId(String rfqNumber, Long companyId);

    @Query(value = "select rfq " +
            "from RequestForQuotation rfq " +
            "where rfq.companyId = :companyId " +
            "and rfq.biddingPackageId = :biddingPackageId " +
            "and ((lower(rfq.rfqNumber) like concat ('%', lower(:query), '%') or COALESCE(:query, '#') = '#') " +
            "         or (lower(rfq.vendor) like concat ('%', lower(:query), '%') or COALESCE(:query, '#') = '#')" +
            "         or (lower(rfq.vendorFullName) like concat ('%', lower(:query), '%') or COALESCE(:query, '#') = '#')) " +
            "   and (:fromEmpty = 1 or rfq.quotationDeadline >= :from) " +
            "   and (:toEmpty = 1 or rfq.quotationDeadline <= :to) " +
            "and (rfq.state in (:state) or COALESCE(:state, '#') = '#') " +
            "and (rfq.vendor in (:vendor) or COALESCE(:vendor, '#') = '#') " +
            "and (rfq.state in (:state) or COALESCE(:state, '#') = '#') " +
            "order by rfq.createDate desc ")
    Page<RequestForQuotation> filterByPurchaseRequisitionId(@Param("companyId") Long companyId,
                                                            @Param("query") String query,
                                                            @Param("biddingPackageId") String biddingPackageId,
                                                            @Param("from") Instant from,
                                                            @Param("fromEmpty") Integer fromEmpty,
                                                            @Param("to") Instant to,
                                                            @Param("toEmpty") Integer toEmpty,
                                                            @Param("vendor") List<String> vendor,
                                                            @Param("state") List<String> state,
                                                            Pageable pageable);

    List<RequestForQuotation> findAllByStateAndQuotationDeadlineBefore(String state, Instant date);

}
