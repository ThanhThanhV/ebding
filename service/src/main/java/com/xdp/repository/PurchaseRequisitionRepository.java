package com.xdp.repository;

import com.xdp.lib.repo.BaseRepo;
import com.xdp.model.PurchaseRequisition;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Date;
import java.util.List;
import java.util.Optional;
import java.util.Set;

@Repository
public interface PurchaseRequisitionRepository extends BaseRepo<PurchaseRequisition, String> {
    @Query(value = "select pr " +
            "from PurchaseRequisition pr " +
            "where pr.companyId = :companyId " +
            "  and ((lower(pr.divisionRefNo) like concat('%', lower(:query), '%') or COALESCE(:query, '#') = '#') " +
            "    or (lower(pr.name) like concat('%', lower(:query), '%') or COALESCE(:query, '#') = '#') " +
            "    or (lower(pr.prNumber) like concat('%', lower(:query), '%') or COALESCE(:query, '#') = '#')) " +
            "  and (pr.priority in (:priority) or COALESCE(:priority, '#') = '#') " +
            "  and (pr.prType in (:prType) or COALESCE(:prType, '#') = '#') " +
            "  and (pr.requester in (:requester) or COALESCE(:requester, '#') = '#') " +
            "  and (pr.requesterUnit in (:requesterUnit) or COALESCE(:requesterUnit, '#') = '#') " +
            "  and (pr.state in (:state) or COALESCE(:state, '#') = '#') " +
            "  and (pr.requestDate >= :from or COALESCE(:from, '1970-01-01 17:01:14.0000000') = '1970-01-01 17:01:14.0000000') " +
            "  and (pr.requestDate <= :to or COALESCE(:to, '1970-01-01 17:01:14.0000000') = '1970-01-01 17:01:14.0000000') " +
            "order by pr.createDate desc")
    Page<PurchaseRequisition> filter(@Param("companyId") Long companyId, @Param("query") String query,
                                     @Param("priority") List<String> priority, @Param("prType") List<String> prType,
                                     @Param("requester") List<String> requester, @Param("requesterUnit") List<String> requesterUnit,
                                     @Param("state") List<String> state, @Param("from") Date from, @Param("to") Date to,
                                     Pageable pageable);

    @Query(value = "select distinct pr " +
            "from PurchaseRequisition pr join RequestForQuotation rfq on pr.prNumber = rfq.prNumber " +
            "where pr.companyId = :companyId " +
            "  and ((lower(pr.divisionRefNo) like concat('%', lower(:query), '%') or COALESCE(:query, '#') = '#') " +
            "    or (lower(pr.name) like concat('%', lower(:query), '%') or COALESCE(:query, '#') = '#') " +
            "    or (lower(pr.prNumber) like concat('%', lower(:query), '%') or COALESCE(:query, '#') = '#')) " +
            "  and (pr.priority in (:priority) or COALESCE(:priority, '#') = '#') " +
            "  and (pr.prType in (:prType) or COALESCE(:prType, '#') = '#') " +
            "  and (pr.estimator in (:estimator) or COALESCE(:estimator, '#') = '#') " +
            "  and (pr.requesterUnit in (:requesterUnit) or COALESCE(:requesterUnit, '#') = '#') " +
            "  and (pr.processState in (:processState) or COALESCE(:processState, '#') = '#') " +
            "  and (pr.costEstRequestReceiving >= :costEstReceivingFrom or COALESCE(:costEstReceivingFrom, '1970-01-01 17:01:14.0000000') = '1970-01-01 17:01:14.0000000') " +
            "  and (pr.costEstRequestReceiving <= :costEstReceivingTo or COALESCE(:costEstReceivingTo, '1970-01-01 17:01:14.0000000') = '1970-01-01 17:01:14.0000000') " +
            "order by pr.createDate desc")
    Page<PurchaseRequisition> filterPREnquireRFQ(@Param("companyId") Long companyId, @Param("query") String query,
                                                 @Param("priority") List<String> priority, @Param("prType") List<String> prType,
                                                 @Param("estimator") List<String> estimator, @Param("requesterUnit") List<String> requesterUnit,
                                                 @Param("processState") List<String> processState,
                                                 @Param("costEstReceivingFrom") Date costEstReceivingFrom, @Param("costEstReceivingTo") Date costEstReceivingTo,
                                                 Pageable pageable);

    Optional<PurchaseRequisition> findByCompanyIdAndId(Long companyId, String id);

    Optional<PurchaseRequisition> findByCompanyIdAndPrNumber(Long companyId, String prNumber);

    Optional<PurchaseRequisition> findByPrNumber(String prNumber);

    List<PurchaseRequisition> findByCompanyIdAndPrTypeAndStateNotLike(Long companyId, String prType, String state);

    @Query(value = "select distinct pr  " +
            "from PurchaseRequisition pr " +
            "         join PurchaseRequisitionItem pri " +
            "              on pr.id = pri.purchaseRequisitionId " +
            "where pr.companyId = :companyId " +
            "and pr.prNumber in (:prNumbers) " +
            "and pri.materialCode not in ( " +
            "    select pri.materialCode " +
            "    from PurchaseRequisitionItem pri " +
            "             join BiddingPackageItem bpi " +
            "                  on pri.materialCode = bpi.materialCode " +
            "    where pri.companyId = :companyId " +
            "      and bpi.prNumber in (:prNumbers) " +
            ")")
    List<PurchaseRequisition> findAvailablePrByType(@Param("companyId") Long companyId, @Param("prNumbers") List<String> prNumbers);

    List<PurchaseRequisition> findByCompanyIdAndIdIn(Long companyId, Set<String> ids);
}