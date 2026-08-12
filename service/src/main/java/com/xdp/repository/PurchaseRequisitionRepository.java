package com.xdp.repository;

import com.xdp.dto.PurchaseRequisitionDto;
import com.xdp.lib.repo.BaseRepo;
import com.xdp.model.PurchaseRequisition;
import com.xdp.model.PurchaseRequisitionItem;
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
public interface PurchaseRequisitionRepository extends BaseRepo<PurchaseRequisition, String> {
    @Query(value = "select DISTINCT pr " +
            "from PurchaseRequisition pr " +
            "left join Share s " +
            "on s.status = 1 and ((pr.prNumber = s.refId and s.refType = 'PurchaseRequisition') " +
            "or (pr.biddingPackageCodes like concat(';', s.refId, ';') and s.refType = 'BiddingPackage' and :follow = 1)) " +
            "where pr.companyId = :companyId " +
            "  and ((lower(pr.divisionRefNo) like concat('%', lower(:query), '%') or COALESCE(:query, '#') = '#') " +
            "    or (lower(pr.name) like concat('%', lower(:query), '%') or COALESCE(:query, '#') = '#') " +
            "    or (lower(pr.buyer) like concat('%', lower(:query), '%') or COALESCE(:query, '#') = '#') " +
            "    or (lower(pr.buyerEmail) like concat('%', lower(:query), '%') or COALESCE(:query, '#') = '#') " +
            "    or (lower(pr.prNumber) like concat('%', lower(:query), '%') or COALESCE(:query, '#') = '#')) " +
            "  and (pr.priority in (:priority) or COALESCE(:priority, '#') = '#') " +
            "  and (pr.prType in (:prType) or COALESCE(:prType, '#') = '#') " +
            "  and (pr.requester in (:requester) or COALESCE(:requester, '#') = '#') " +
            "  and (pr.requesterUnit in (:requesterUnit) or COALESCE(:requesterUnit, '#') = '#') " +
            "  and (pr.state in (:state) or COALESCE(:state, '#') = '#') " +
            "  and (pr.buyer in (:buyerCodes) or COALESCE(:buyerCodes, '#') = '#') " +
            "  and (pr.costEstimateProcessing in (:costEstimateProcessing) or COALESCE(:costEstimateProcessing, '#') = '#') " +
            "  and (:fromEmpty = 1 or pr.requestDate >= :from) " +
            "  and (:toEmpty = 1 or pr.requestDate <= :to) " +
            "  and ((s.grantType = 'User' and s.grantId in (:userIds)) " +
            "      or (s.grantType = 'Group' and s.grantId in (:groups)) " +
            "      or (s.grantType = 'Org' and s.grantId like concat('/', :orgId, '/')) " +
            "      or pr.buyerEmail in (:userIds) or pr.buyerUid in (:userIds) or COALESCE(:full, 0) = 1) " +
            "order by pr.createDate desc")
    Page<PurchaseRequisition> filter(@Param("companyId") Long companyId,
                                     @Param("query") String query,
                                     @Param("priority") List<String> priority,
                                     @Param("prType") List<String> prType,
                                     @Param("requester") List<String> requester,
                                     @Param("requesterUnit") List<String> requesterUnit,
                                     @Param("state") List<String> state,
                                     @Param("buyerCodes") List<String> buyerCodes,
                                     @Param("from") Instant from,
                                     @Param("fromEmpty") Integer fromEmpty,
                                     @Param("to") Instant to,
                                     @Param("toEmpty") Integer toEmpty,
                                     @Param("costEstimateProcessing") List<String> costEstimateProcessing,
                                     @Param("full") Integer full,
                                     @Param("userIds") List<String> userIds,
                                     @Param("groups") List<String> groups,
                                     @Param("follow") int follow,
                                     @Param("orgId") String orgId,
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
            "  and (pr.costEstRequestReceiving >= :costEstReceivingFrom OR :costEstReceivingFrom IS NULL) " +
            "  and (pr.costEstRequestReceiving <= :costEstReceivingTo OR :costEstReceivingTo IS NULL) " +
            " and (lower(pr.purchaseRequisitionUserCreateId) like concat('%', lower(:purchaseRequisitionUserCreateId), '%') or COALESCE(:purchaseRequisitionUserCreateId, '#') = '#') " +
            "order by pr.createDate desc")
    Page<PurchaseRequisition> filterPREnquireRFQ(@Param("companyId") Long companyId,
                                                 @Param("query") String query,
                                                 @Param("priority") List<String> priority,
                                                 @Param("prType") List<String> prType,
                                                 @Param("estimator") List<String> estimator,
                                                 @Param("requesterUnit") List<String> requesterUnit,
                                                 @Param("processState") List<String> processState,
                                                 @Param("costEstReceivingFrom") Instant costEstReceivingFrom,
                                                 @Param("costEstReceivingTo") Instant costEstReceivingTo,
                                                 @Param("purchaseRequisitionUserCreateId") String purchaseRequisitionUserCreateId,
                                                 Pageable pageable);

    Optional<PurchaseRequisition> findByCompanyIdAndId(Long companyId, String id);

    Optional<PurchaseRequisition> findByCompanyIdAndPrNumber(Long companyId, String prNumber);

    Optional<PurchaseRequisition> findByCompanyIdAndBiddingPackageId(Long companyId, String biddingPackageId);


    Optional<PurchaseRequisition> findByPrNumber(String prNumber);

    Optional<PurchaseRequisition> findByProcurementRequestId(Long procurementRequestId);

    @Query("SELECT pr FROM PurchaseRequisition pr WHERE " +
            "pr.companyId = :companyId AND " +
            "(COALESCE(:prType, '') = '' OR pr.prType LIKE :prType) AND " +
            "pr.state NOT LIKE :state")
    List<PurchaseRequisition> findByCompanyIdAndPrTypeAndStateNotLike(
            @Param("companyId") Long companyId,
            @Param("prType") String prType,
            @Param("state") String state);

    @Query(value = "select distinct pr " +
            " from PurchaseRequisitionItem puri " +
            "join PurchaseRequisition pr on puri.purchaseRequisitionId = pr.id " +
            "where pr.companyId = :companyId " +
            "and pr.id in (:prIds) " +
            "and pr.status = 1 " +
            "and pr.divisionRefNo is not null " +
            "and puri.id not in ( " +
            "select pri.id " +
            "from PurchaseRequisitionItem pri " +
            "join BiddingPackageItem bipi " +
            "on pri.id = bipi.prItemId " +
            "where pri.companyId = :companyId " +
            "and bipi.status = 1 " +
            ")"
    )
    List<PurchaseRequisition> findAvailablePrByType(
            @Param("companyId") Long companyId,
            @Param("prIds") List<String> prIds);

    @Query(value = "select distinct puri.purchase_requisition_id " +
            "from {h-schema}purchase_requisition_item puri " +
            "left join ( " +
            "   select bpi.pr_item_id, sum(bpi.quantity) as used_quantity " +
            "   from {h-schema}bidding_package_item bpi " +
            "   where bpi.status = 1 " +
            "   and (bpi.state = 'NORMAL' or bpi.state is null) " +
            "   and (bpi.bidding_package_code <> :biddingPackageCode or COALESCE(:biddingPackageCode, '#') = '#') " +
            "   group by bpi.pr_item_id " +
            ") u on u.pr_item_id = puri.id " +
            "where puri.company_id = :companyId " +
            "and puri.status = 1 " +
            "and puri.quantity - COALESCE(u.used_quantity, 0) > 0",
            nativeQuery = true)
    List<String> findPrIdsHavingRemainingQuantity(@Param("companyId") Long companyId,
                                                  @Param("biddingPackageCode") String biddingPackageCode);

    @Query(value = "select DISTINCT pr " +
            "from PurchaseRequisition pr " +
            "left join Share s " +
            "on s.status = 1 and  ((pr.prNumber = s.refId and s.refType = 'PurchaseRequisition') " +
            "or (pr.biddingPackageCodes like concat(';', s.refId, ';') and s.refType = 'BiddingPackage' and :follow = 1)) " +
            "where pr.companyId = :companyId " +
            "   and pr.status = :status " +
            "   and (pr.buyerUid = :userId or COALESCE(:byBuyer, 0) = 0) " +
            "   and pr.divisionRefNo is not null " +
            "   and pr.id in (:prIds) " +
            "   and (pr.state in (:state) or coalesce(:state, '#') = '#' )" +
            "  and ((s.grantType = 'User' and s.grantId in (:userIds)) " +
            "      or (s.grantType = 'Group' and s.grantId in (:groups)) " +
            "      or (s.grantType = 'Org' and s.grantId like concat('/', :orgId, '/')) " +
            "      or pr.createBy in (:userIds) or pr.buyerEmail in (:userIds) or pr.buyerUid in (:userIds) or COALESCE(:full, 0) = 1) " +
            "order by pr.createDate desc")
    List<PurchaseRequisition> findByCompanyIdAndStatusAndDivisionRefNoNotNullAndIdInAndStateIn(
            Long companyId, int status, List<String> prIds, List<String> state, Integer full, List<String> userIds,
            String userId, List<String> groups, int follow, String orgId, int byBuyer);

    List<PurchaseRequisition> findByCompanyIdAndIdIn(Long companyId, Set<String> ids);

    List<PurchaseRequisition> findByCompanyIdAndPrNumberIn(Long companyId, Set<String> prNumber);

    @Query(value = "select pri " +
            "from PurchaseRequisitionItem pri join BiddingPackageItem bpi " +
            "on pri.id = bpi.prItemId " +
            "where pri.companyId = :companyId " +
            "and pri.status = 1 " +
            "and bpi.status = 1 " +
            "and pri.purchaseRequisitionId in (:prIds) ")
    List<PurchaseRequisitionItem> filterPrItemInBiddingPackage(@Param("companyId") Long companyId,
                                                               @Param("prIds") List<String> prIds);

    PurchaseRequisition findTopByCompanyIdAndPrNumberInAndStatusOrderByTotalBaseAmountDesc(Long companyId, List<String> prNumber, int status);

    Boolean existsByCompanyIdAndPrNumberInAndPriorityInAndStatus(Long companyId, List<String> prNumber, List<String> priorities, int status);

    @Query(value = "select pr " +
            " from PurchaseRequisition pr " +
            "where pr.companyId = :companyId " +
            "and pr.status = 1 ")
    List<PurchaseRequisition> findByCompanyId(@Param("companyId") Long companyId);

    @Query(value = "select pr " +
            " from PurchaseRequisition pr " +
            "where pr.companyId = :companyId ")
    Page<PurchaseRequisition> findByCompanyId(Long companyId, Pageable pageable);

    @Query(value = "select pr " +
            " from PurchaseRequisition pr " +
            "where pr.companyId = :companyId " +
            "and pr.biddingPackageCodes like concat(';', :biddingPackageCode, ';')")
    List<PurchaseRequisition> findByCompanyIdAndBiddingPackageCode(Long companyId, String biddingPackageCode);

    boolean existsByBiddingPackageIdAndCompanyId(String biddingPackageId, Long companyId);

    boolean existsByBiddingPackageIdAndIdNot(String biddingPackageId, String id);

    List<PurchaseRequisition> findAllByCompanyIdAndBiddingPackageId(Long companyId, String biddingPackageId);

    @Query("SELECT new com.xdp.dto.PurchaseRequisitionDto(pr.id, pr.purchaseRequisitionCreateDate, pr.purchaseRequisitionUserCreateId, pr.status, pr.state, pr.biddingPackageId, bp.code, bp.name, pr.processState) " +
            "FROM PurchaseRequisition pr " +
            "LEFT JOIN BiddingPackage bp ON pr.biddingPackageId = bp.id " +
            "WHERE pr.companyId = :companyId " +
            "and ((lower(bp.name) like concat('%', lower(:query), '%') or COALESCE(:query, '#') = '#')" +
            "or (lower(bp.code) like concat('%', lower(:query), '%') or COALESCE(:query, '#') = '#')) " +
            "and (pr.purchaseRequisitionUserCreateId in (:purchaseRequisitionUserCreateId) or COALESCE(:purchaseRequisitionUserCreateId, '#') = '#') " +
            "and (pr.processState in (:processState) or COALESCE(:processState, '#') = '#') " +
            "  and (:fromEmpty = 1 or pr.purchaseRequisitionCreateDate >= :from) " +
            "  and (:toEmpty = 1 or pr.purchaseRequisitionCreateDate <= :to) " +
            "order by pr.createDate desc ")
    Page<PurchaseRequisitionDto> newFilter(@Param("companyId") Long companyId,
                                           @Param("query") String query,
                                           @Param("from") Instant from,
                                           @Param("fromEmpty") Integer fromEmpty,
                                           @Param("to") Instant to,
                                           @Param("toEmpty") Integer toEmpty,
                                           @Param("purchaseRequisitionUserCreateId") List<String> purchaseRequisitionUserCreateId,
                                           @Param("processState") List<String> processState,
                                           Pageable pageable);
}