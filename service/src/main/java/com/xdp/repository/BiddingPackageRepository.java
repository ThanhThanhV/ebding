package com.xdp.repository;

import com.xdp.dto.BpBdInterface;
import com.xdp.dto.PortalBiddingPackageInterface;
import com.xdp.lib.repo.BaseRepo;
import com.xdp.model.BiddingPackage;
import com.xdp.model.ProcurementPlan;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.*;

@Repository
public interface BiddingPackageRepository extends BaseRepo<BiddingPackage, String>, CustomBiddingPackageRepository {

    List<BiddingPackage> findByCompanyIdAndIdInAndStatus(Long companyId, List<String> ids, int status);
    Optional<BiddingPackage> findByCompanyIdAndIdAndStatus(Long companyId, String id, int status);

    List<BiddingPackage> findByCompanyIdAndStatus(Long companyId, Integer status);

    @Query(value = "select DISTINCT pa " +
            "from BiddingPackage pa " +
            "left join Share s " +
            "on s.status = 1 and  pa.code = s.refId and s.refType = 'BiddingPackage' " +
            "where pa.companyId = :companyId " +
            "  and pa.status = 1 " +
            "  and (((lower(pa.code)) like concat('%', lower(:query), '%') or COALESCE(:query, '#') = '#') " +
            "    or ((lower(pa.email)) like concat('%', lower(:query), '%') or COALESCE(:query, '#') = '#')" +
            "    or ((lower(pa.buyerFullName)) like concat('%', lower(:query), '%') or COALESCE(:query, '#') = '#')" +
            "    or ((lower(pa.prNumbers)) like concat('%', lower(:query), '%') or COALESCE(:query, '#') = '#')" +
            "    or (lower(pa.name) like concat('%', lower(:query), '%') or COALESCE(:query, '#') = '#')) " +
            "  and (pa.state in (:state) or COALESCE(:state, '#') = '#') " +
            "  and (pa.biddingType in (:biddingType) or COALESCE(:biddingType, '#') = '#') " +
            "  and (pa.vendorSelectionMethod in (:vendorSelectionMethod) or COALESCE(:vendorSelectionMethod, '#') = '#') " +
            "  and (pa.contractType in (:contractType) or COALESCE(:contractType, '#') = '#') " +
            "  and (pa.biddingPackageType in (:biddingPackageType) or COALESCE(:biddingPackageType, '#') = '#') " +
            "  and (pa.prNumbers in (:prNumbers) or COALESCE(:prNumbers, '#') = '#')" +
            "  and (pa.buyer in (:buyerCodes) or COALESCE(:buyerCodes, '#') = '#')" +
            "  and ((pa.partCodes <> pa.currentPartCodes or pa.state = 'CANCEL') or COALESCE(:isCanceled, 0) = 0) " +
            "  and (pa.currentPartCodes IS NOT NULL or COALESCE(:canCancel, 0) = 0) " +
            "  and (pa.filterCloseTime IS NULL or pa.filterCloseTime BETWEEN :closeTimeStart AND :closeTimeEnd) " +
            "  and (pa.overCostEstimate = (:overCostEstimate) or COALESCE(:overCostEstimate, '#') = '#') " +
            "  and ((s.grantType = 'User' and s.grantId in (:userIds)) " +
            "      or (s.grantType = 'Group' and s.grantId in (:groups)) " +
            "      or (s.grantType = 'Org' and s.grantId like concat('/', :orgId, '/')) " +
            "      or pa.createBy in (:userIds) or COALESCE(:full, 0) = 1) "
    )
    Page<BiddingPackage> filterDesc(@Param("companyId") Long companyId,
                                    @Param("query") String query,
                                    @Param("state") List<String> state,
                                    @Param("biddingType") List<String> biddingType,
                                    @Param("vendorSelectionMethod") List<String> vendorSelectionMethod,
                                    @Param("contractType") List<String> contractType,
                                    @Param("biddingPackageType") List<String> biddingPackageType,
                                    @Param("prNumbers") List<String> prNumbers,
                                    @Param("buyerCodes") List<String> buyerCodes,
                                    @Param("isCanceled") Integer isCanceled,
                                    @Param("canCancel") Integer canCancel,
                                    @Param("overCostEstimate") String overCostEstimate,
                                    @Param("full") Integer full,
                                    @Param("userIds") List<String> userIds,
                                    @Param("groups") List<String> groups,
                                    @Param("orgId") String orgId,
                                    @Param("closeTimeStart") Date closeTimeStart,
                                    @Param("closeTimeEnd") Date closeTimeEnd,
                                    Pageable pageable);

    @Query(value = "select DISTINCT pa " +
            " from BiddingPackage pa " +
            "inner join BiddingReport b " +
            "on pa.code = b.biddingPackageCode " +
            "left join PolicyDeployAndTeam p " +
            "on p.status = 1 and  pa.code = p.biddingId " +
            "where pa.companyId = :companyId" +
            " and pa.biddingType IN :biddingTypes" +
            " and (pa.totalAmount > 5000000000)" +
            " and (pa.vendorSelectionMethod IN ('VSM_ONE_PHASE_ONE_BRIEFCASE','VSM_ONE_PHASE_TWO_BRIEFCASE'))" +
            " and (p.deploymentTeamId ='TEAM_TYPE_EXPERT_LCNT_RESULT')" +
            " and (b.state IN ('CONFIRM','APPROVED'))"
    )
    Page<BiddingPackage> findByBiddingTypeIn(@Param("companyId") Long companyId,
                                             @Param("biddingTypes") List<String> biddingTypes, Pageable pageable);

    @Query(value = "select DISTINCT pa " +
            "from BiddingPackage pa " +
            "left join Share s " +
            "on s.status = 1 and  pa.code = s.refId and s.refType = 'BiddingPackage' " +
            "where pa.companyId = :companyId " +
            "  and pa.status = 1 " +
            "  and (((lower(pa.code)) like concat('%', lower(:query), '%') or COALESCE(:query, '#') = '#') " +
            "    or ((lower(pa.email)) like concat('%', lower(:query), '%') or COALESCE(:query, '#') = '#')" +
            "    or ((lower(pa.buyerFullName)) like concat('%', lower(:query), '%') or COALESCE(:query, '#') = '#')" +
            "    or ((lower(pa.prNumbers)) like concat('%', lower(:query), '%') or COALESCE(:query, '#') = '#')" +
            "    or (lower(pa.name) like concat('%', lower(:query), '%') or COALESCE(:query, '#') = '#')) " +
            "  and (pa.state in (:state) or COALESCE(:state, '#') = '#') " +
            "  and (pa.biddingType in (:biddingType) or COALESCE(:biddingType, '#') = '#') " +
            "  and (pa.vendorSelectionMethod in (:vendorSelectionMethod) or COALESCE(:vendorSelectionMethod, '#') = '#') " +
            "  and (pa.contractType in (:contractType) or COALESCE(:contractType, '#') = '#') " +
            "  and (pa.biddingPackageType in (:biddingPackageType) or COALESCE(:biddingPackageType, '#') = '#') " +
            "  and (pa.prNumbers in (:prNumbers) or COALESCE(:prNumbers, '#') = '#')" +
            "  and (pa.buyer in (:buyerCodes) or COALESCE(:buyerCodes, '#') = '#')" +
            "  and ((pa.partCodes <> pa.currentPartCodes or pa.state = 'CANCEL') or COALESCE(:isCanceled, 0) = 0) " +
            "  and (pa.currentPartCodes IS NOT NULL or COALESCE(:canCancel, 0) = 0) " +
            "  and (pa.filterCloseTime BETWEEN :closeTimeStart AND :closeTimeEnd) " +
            "  and (pa.overCostEstimate = (:overCostEstimate) or COALESCE(:overCostEstimate, '#') = '#') " +
            "  and ((s.grantType = 'User' and s.grantId in (:userIds)) " +
            "      or (s.grantType = 'Group' and s.grantId in (:groups)) " +
            "      or (s.grantType = 'Org' and s.grantId like concat('/', :orgId, '/')) " +
            "      or pa.createBy in (:userIds) or COALESCE(:full, 0) = 1) "
    )
    Page<BiddingPackage> filterAsc(@Param("companyId") Long companyId,
                                   @Param("query") String query,
                                   @Param("state") List<String> state,
                                   @Param("biddingType") List<String> biddingType,
                                   @Param("vendorSelectionMethod") List<String> vendorSelectionMethod,
                                   @Param("contractType") List<String> contractType,
                                   @Param("biddingPackageType") List<String> biddingPackageType,
                                   @Param("prNumbers") List<String> prNumbers,
                                   @Param("buyerCodes") List<String> buyerCodes,
                                   @Param("isCanceled") Integer isCanceled,
                                   @Param("canCancel") Integer canCancel,
                                   @Param("overCostEstimate") String overCostEstimate,
                                   @Param("full") Integer full,
                                   @Param("userIds") List<String> userIds,
                                   @Param("groups") List<String> groups,
                                   @Param("orgId") String orgId,
                                   @Param("closeTimeStart") Date closeTimeStart,
                                   @Param("closeTimeEnd") Date closeTimeEnd,
                                   Pageable pageable);

    @Query(value = "select DISTINCT pa " +
            "from BiddingPackage pa " +
            "inner join BiddingPackagePart bpp " +
            "on pa.code = bpp.biddingPackageCode " +
            "left join Share s " +
            "on s.status = 1 and  pa.code = s.refId and s.refType = 'BiddingPackage' " +
            "where pa.companyId = :companyId " +
            "  and pa.status = 1 " +
            "  and (bpp.state in (:partState) or COALESCE(:partState, '#') = '#') " +
            "  and (((lower(pa.code)) like concat('%', lower(:query), '%') or COALESCE(:query, '#') = '#') " +
            "    or ((lower(pa.email)) like concat('%', lower(:query), '%') or COALESCE(:query, '#') = '#')" +
            "    or ((lower(pa.buyerFullName)) like concat('%', lower(:query), '%') or COALESCE(:query, '#') = '#')" +
            "    or (lower(pa.name) like concat('%', lower(:query), '%') or COALESCE(:query, '#') = '#')) " +
            "  and (pa.state in (:state) or COALESCE(:state, '#') = '#') " +
            "  and (pa.biddingType in (:biddingType) or COALESCE(:biddingType, '#') = '#') " +
            "  and (pa.vendorSelectionMethod in (:vendorSelectionMethod) or COALESCE(:vendorSelectionMethod, '#') = '#') " +
            "  and (pa.contractType in (:contractType) or COALESCE(:contractType, '#') = '#') " +
            "  and (pa.biddingPackageType in (:biddingPackageType) or COALESCE(:biddingPackageType, '#') = '#') " +
            "  and (pa.prNumbers in (:prNumbers) or COALESCE(:prNumbers, '#') = '#')" +
            "  and (pa.buyer in (:buyerCodes) or COALESCE(:buyerCodes, '#') = '#')" +
            "  and ((pa.partCodes <> pa.currentPartCodes or pa.state = 'CANCEL') or COALESCE(:isCanceled, 0) = 0) " +
            "  and (pa.currentPartCodes IS NOT NULL or COALESCE(:canCancel, 0) = 0) " +
            "  and (pa.overCostEstimate = (:overCostEstimate) or COALESCE(:overCostEstimate, '#') = '#') " +
            "  and (pa.filterCloseTime IS NULL or pa.filterCloseTime BETWEEN :closeTimeStart AND :closeTimeEnd) " +
            "  and ((s.grantType = 'User' and s.grantId in (:userIds)) " +
            "      or (s.grantType = 'Group' and s.grantId in (:groups)) " +
            "      or (s.grantType = 'Org' and s.grantId like concat('/', :orgId, '/')) " +
            "      or pa.createBy in (:userIds) or COALESCE(:full, 0) = 1) "
    )
    Page<BiddingPackage> filterByPartDesc(@Param("companyId") Long companyId,
                                          @Param("query") String query,
                                          @Param("state") List<String> state,
                                          @Param("biddingType") List<String> biddingType,
                                          @Param("partState") List<String> partState,
                                          @Param("vendorSelectionMethod") List<String> vendorSelectionMethod,
                                          @Param("contractType") List<String> contractType,
                                          @Param("biddingPackageType") List<String> biddingPackageType,
                                          @Param("prNumbers") List<String> prNumbers,
                                          @Param("buyerCodes") List<String> buyerCodes,
                                          @Param("isCanceled") Integer isCanceled,
                                          @Param("canCancel") Integer canCancel,
                                          @Param("overCostEstimate") String overCostEstimate,
                                          @Param("full") Integer full,
                                          @Param("userIds") List<String> userIds,
                                          @Param("groups") List<String> groups,
                                          @Param("orgId") String orgId,
                                          @Param("closeTimeStart") Date closeTimeStart,
                                          @Param("closeTimeEnd") Date closeTimeEnd,
                                          Pageable pageable);

    @Query(value = "select DISTINCT pa " +
            "from BiddingPackage pa " +
            "inner join BiddingPackagePart bpp " +
            "on pa.code = bpp.biddingPackageCode " +
            "left join Share s " +
            "on s.status = 1 and  pa.code = s.refId and s.refType = 'BiddingPackage' " +
            "where pa.companyId = :companyId " +
            "  and pa.status = 1 " +
            "  and (bpp.state in (:partState) or COALESCE(:partState, '#') = '#') " +
            "  and (((lower(pa.code)) like concat('%', lower(:query), '%') or COALESCE(:query, '#') = '#') " +
            "    or ((lower(pa.email)) like concat('%', lower(:query), '%') or COALESCE(:query, '#') = '#')" +
            "    or ((lower(pa.buyerFullName)) like concat('%', lower(:query), '%') or COALESCE(:query, '#') = '#')" +
            "    or (lower(pa.name) like concat('%', lower(:query), '%') or COALESCE(:query, '#') = '#')) " +
            "  and (pa.state in (:state) or COALESCE(:state, '#') = '#') " +
            "  and (pa.biddingType in (:biddingType) or COALESCE(:biddingType, '#') = '#') " +
            "  and (pa.vendorSelectionMethod in (:vendorSelectionMethod) or COALESCE(:vendorSelectionMethod, '#') = '#') " +
            "  and (pa.contractType in (:contractType) or COALESCE(:contractType, '#') = '#') " +
            "  and (pa.biddingPackageType in (:biddingPackageType) or COALESCE(:biddingPackageType, '#') = '#') " +
            "  and (pa.prNumbers in (:prNumbers) or COALESCE(:prNumbers, '#') = '#')" +
            "  and (pa.buyer in (:buyerCodes) or COALESCE(:buyerCodes, '#') = '#')" +
            "  and ((pa.partCodes <> pa.currentPartCodes or pa.state = 'CANCEL') or COALESCE(:isCanceled, 0) = 0) " +
            "  and (pa.currentPartCodes IS NOT NULL or COALESCE(:canCancel, 0) = 0) " +
            "  and (pa.overCostEstimate = (:overCostEstimate) or COALESCE(:overCostEstimate, '#') = '#') " +
            "  and (pa.filterCloseTime BETWEEN :closeTimeStart AND :closeTimeEnd) " +
            "  and ((s.grantType = 'User' and s.grantId in (:userIds)) " +
            "      or (s.grantType = 'Group' and s.grantId in (:groups)) " +
            "      or (s.grantType = 'Org' and s.grantId like concat('/', :orgId, '/')) " +
            "      or pa.createBy in (:userIds) or COALESCE(:full, 0) = 1) "
    )
    Page<BiddingPackage> filterByPartAsc(@Param("companyId") Long companyId,
                                         @Param("query") String query,
                                         @Param("state") List<String> state,
                                         @Param("biddingType") List<String> biddingType,
                                         @Param("partState") List<String> partState,
                                         @Param("vendorSelectionMethod") List<String> vendorSelectionMethod,
                                         @Param("contractType") List<String> contractType,
                                         @Param("biddingPackageType") List<String> biddingPackageType,
                                         @Param("prNumbers") List<String> prNumbers,
                                         @Param("buyerCodes") List<String> buyerCodes,
                                         @Param("isCanceled") Integer isCanceled,
                                         @Param("canCancel") Integer canCancel,
                                         @Param("overCostEstimate") String overCostEstimate,
                                         @Param("full") Integer full,
                                         @Param("userIds") List<String> userIds,
                                         @Param("groups") List<String> groups,
                                         @Param("orgId") String orgId,
                                         @Param("closeTimeStart") Date closeTimeStart,
                                         @Param("closeTimeEnd") Date closeTimeEnd,
                                         Pageable pageable);

    @Query(value = "select DISTINCT pa " +
            "from BiddingPackage pa " +
            "left join Share s " +
            "on s.status = 1 and  pa.code = s.refId and s.refType = 'BiddingPackage' " +
            "where pa.companyId = :companyId " +
            "  and pa.status = 1 " +
            "  and (((lower(pa.code)) like concat('%', lower(:query), '%') or COALESCE(:query, '#') = '#') " +
            "    or (lower(pa.name) like concat('%', lower(:query), '%') or COALESCE(:query, '#') = '#')) " +
            "  and (pa.code in (:code) or COALESCE(:code, '#') = '#' ) " +
            "  and (pa.state in (:state) or COALESCE(:state, '#') = '#') " +
            "  and (pa.biddingType in (:biddingType) or COALESCE(:biddingType, '#') = '#') " +
            "  and (pa.vendorSelectionMethod in (:vendorSelectionMethod) or COALESCE(:vendorSelectionMethod, '#') = '#') " +
            "  and (pa.contractType in (:contractType) or COALESCE(:contractType, '#') = '#') " +
            "  and (pa.biddingPackageType in (:biddingPackageType) or COALESCE(:biddingPackageType, '#') = '#') " +
            "  and ((s.grantType = 'User' and s.grantId in (:userIds)) " +
            "      or (s.grantType = 'Group' and s.grantId in (:groups)) " +
            "      or (s.grantType = 'Org' and s.grantId like concat('/', :orgId, '/')) " +
            "      or pa.createBy in (:userIds) or COALESCE(:full, 0) = 1) " +
            "order by pa.createDate desc")
    Page<BiddingPackage> filterV2(@Param("companyId") Long companyId,
                                  @Param("code") List<String> code,
                                  @Param("state") List<String> state,
                                  @Param("biddingType") List<String> biddingType,
                                  @Param("vendorSelectionMethod") List<String> vendorSelectionMethod,
                                  @Param("contractType") List<String> contractType,
                                  @Param("biddingPackageType") List<String> biddingPackageType,
                                  @Param("query") String query,
                                  @Param("full") Integer full,
                                  @Param("userIds") List<String> userIds,
                                  @Param("groups") List<String> groups,
                                  @Param("orgId") String orgId,
                                  Pageable pageable);

    Optional<BiddingPackage> findByCompanyIdAndCodeAndStatus(Long companyId, String code, int status);

    List<BiddingPackage> findByCompanyIdAndStatusAndStateIn(Long companyId, int status, List<String> states);

    Optional<BiddingPackage> findByCodeAndStatus(String code, int status);
    @Query("""
    SELECT bp.id
    FROM BiddingPackage bp
    WHERE bp.companyId = :companyId
      AND bp.code IN (:codes)
      AND bp.state = :state
""")
    List<String> findIdsByCodesAndStateAndCompanyId(
            @Param("companyId") Long companyId,
            @Param("codes") List<String> codes,
            @Param("state") String state
    );


    Optional<BiddingPackage> findByCodeAndStatusAndStateIn(String code, int status, List<String> states);

    Optional<BiddingPackage> findByCompanyIdAndCodeAndStateIn(Long companyId, String code, List<String> states);

    Optional<BiddingPackage> findByCode(String code);
    List<BiddingPackage> findByCodeIn(List<String> code);

    @Query(value = "select bp " +
            "from BiddingPackage bp " +
            "where bp.companyId = :companyId " +
            "  and bp.state = 'VENDOR_SELECTION_PLAN' " +
            "  and bp.status = 1 " +
            "  and bp.code not in ( " +
            "    select bp.code " +
            "    from BiddingPackage bp " +
            "             join VendorSelectionPlan vsp " +
            "                  on bp.code = vsp.biddingPackageCode " +
            "    where bp.companyId = :companyId " +
            "      and bp.status = 1 " +
            "      and vsp.status = 1 " +
            "      and vsp.state <> 'CANCEL' " +
            ") " +
            "  and (((lower(bp.code)) like concat('%', lower(:query), '%') or COALESCE(:query, '#') = '#') " +
            "    or (lower(bp.name) like concat('%', lower(:query), '%') or COALESCE(:query, '#') = '#')) " +
            "order by bp.createDate desc "
    )
    Page<BiddingPackage> filterAvailableBiddingPackages
            (@Param("companyId") Long companyId, @Param("query") String query, Pageable pageable);

    @Query(value = "select bip.id as biddingPackageId," +
            " bip.code as biddingPackageCode, bip.name as biddingPackageName,  " +
            "bip.buyerUnit as buyerUnit, bip.state as biddingPackageState, bid.state as biddingDocumentState, " +
            "bid.type as typeDocument, bip.biddingType as biddingType, " +
            "bid.createDate as createDate " +
            "from BiddingPackage bip join BiddingDocument bid " +
            "on ((bip.code = bid.biddingCode) or (bip.biddingType like '%short_term%')) " +
            "where bip.companyId = :companyId " +
            "  and (((lower(bip.code)) like concat('%', lower(:query), '%') or COALESCE(:query, '#') = '#') " +
            "    or (lower(bip.name) like concat('%', lower(:query), '%') or COALESCE(:query, '#') = '#')) " +
            "and bip.status = 1 " +
            "and bid.status = 1 " +
//            "and bid.state = 'NEW' " +
            "and ((bip.state = 'VENDOR_SELECTION_PLAN') or (bip.biddingType like '%short_term%')) " +
            "and bid.biddingType in ('DOMESTIC_LIMITED_BIDDING', 'INTERNATIONAL_LIMITED_BIDDING', " +
            "                        'DOMESTIC_SHORT_TERM_COMPETITIVE_OFFER', 'INTERNATIONAL_SHORT_TERM_COMPETITIVE_OFFER', " +
            "                        'APPOINTING_DOMESTIC_CONTRACTOR','DOMESTIC_OPEN_BIDDING','COMPETITIVE_OFFER','BIDDING') " +
            "order by bid.createDate desc ")
    List<BpBdInterface> filterBpForTenderInvitationLetter(@Param("companyId") Long companyId, @Param("query") String query);

    @Query(value = "select bip.id as biddingPackageId," +
            " bip.code as biddingPackageCode, bip.name as biddingPackageName,  " +
            "bip.buyerUnit as buyerUnit, bip.state as biddingPackageState, " +
            " bip.biddingType as biddingType " +
            "from BiddingPackage bip " +
            "where bip.companyId = :companyId " +
            "  and (((lower(bip.code)) like concat('%', lower(:query), '%') or COALESCE(:query, '#') = '#') " +
            "    or (lower(bip.name) like concat('%', lower(:query), '%') or COALESCE(:query, '#') = '#')) " +
            "and bip.status = 1 " +
            "and bip.biddingType = :biddingTypes " +
//            "and bid.state = 'NEW' " +
            "and (bip.state = 'VENDOR_SELECTION_PLAN') ")
    List<BpBdInterface> filterBpForTenderInvitationLetterForShortTender(@Param("companyId") Long companyId,
                                                                        @Param("query") String query,
                                                                        @Param("biddingTypes") String biddingTypes);


    @Query(value = "select DISTINCT bip.id as biddingPackageId," +
            " bip.code as biddingPackageCode," +
            " bip.name as biddingPackageName,  " +
            "bip.buyerUnit as buyerUnit, bip.state as biddingPackageState," +
            " bid.state as biddingDocumentState, " +
            "bid.type as typeDocument, " +
            "bip.biddingType as biddingType, " +
            "bip.vendorSelectionMethod as vendorSelectionMethod, " +
            "bip.biddingPackageType as biddingPackageType, " +
            "bip.totalAmount as totalAmount, " +
            "bip.estimatedCost as estimatedCost, " +
            "bip.estimatedCostInWord as estimatedCostInWord, " +
            "bip.packageNumber as packageNumber, " +
            "bip.prNumbers as prNumbers, " +
            "bip.executionTerm as executionTerm,  " +
            "bip.executionTimeUnit as executionTimeUnit, " +
            "bip.warrantyTerm as warrantyTerm, " +
            "bip.warrantyTimeUnit as warrantyTimeUnit, " +
            "bip.deliverTerm as deliverTerm, " +
            "bip.deliverTimeUnit as deliverTimeUnit, " +
            "bip.fundResource as fundResource, " +
            "bip.closeTime as closeTime, " +
            "bip.openTime as openTime, " +
            "bip.newCloseTime as newCloseTime, " +
            "bip.newOpenTime as newOpenTime, " +
            "bip.validityBids as validityBids, " +
            "bip.validityBidsTimeUnit as validityBidsTimeUnit, " +
            "bip.modifiedValidityBids as modifiedValidityBids, " +
            "bip.modifiedValidityBidsTimeUnit as modifiedValidityBidsTimeUnit, " +
            "bip.divisionRefNos as divisionRefNos, " +
            "bip.reason as reason, " +
            "bip.contractType as contractType, " +
            "bip.biddingForm as biddingForm " +
            "from BiddingPackage bip " +
            "join BiddingDocument bid " +
            "on bip.code = bid.biddingCode " +
            "left join Share s " +
            "on s.status = 1 and  bip.code = s.refId and s.refType = 'BiddingPackage' " +
            "where bip.code not in ( " +
            "   select tn.biddingCode from TenderNotice tn " +
            "   where tn.status <> 0 " +
            "   and (tn.type = :type or COALESCE(:type, '#') = '#' ) " +
            "   group by tn.biddingCode " +
            ")" +
            "and bip.companyId = :companyId " +
            "  and (((lower(bip.code)) like concat('%', lower(:query), '%') or COALESCE(:query, '#') = '#') " +
            "    or (lower(bip.name) like concat('%', lower(:query), '%') or COALESCE(:query, '#') = '#')) " +
            "and bip.status = 1 " +
            "and bid.status = 1 " +
            "and (bid.state in (:biddingDocumentState) or COALESCE(:biddingDocumentState, '#') = '#') " +
            "and (bip.state in (:biddingPackageState) or COALESCE(:biddingPackageState, '#') = '#')  " +
            "and (bip.vendorSelectionMethod in (:vendorSelectionMethod) or COALESCE(:vendorSelectionMethod, '#') = '#')  " +
            "and (bip.contractType in (:contractType) or COALESCE(:contractType, '#') = '#') " +
            "and (bid.biddingType in (:biddingType) or COALESCE(:biddingType, '#') = '#') " +
            "and (bid.type in (:typeDocument) or COALESCE(:typeDocument, '#') = '#') " +
            "and (bip.biddingPackageType in (:biddingPackageType) or COALESCE(:biddingPackageType, '#') = '#') " +
            "  and ((s.grantType = 'User' and s.grantId in (:userIds)) " +
            "      or (s.grantType = 'Group' and s.grantId in (:groups)) " +
            "      or (s.grantType = 'Org' and s.grantId like concat('/', :orgId, '/')) " +
            "      or bip.createBy in (:userIds) or COALESCE(:full, 0) = 1) " +
            "")
    Page<BpBdInterface> filterByBiddingPackageAndBiddingDocument(@Param("companyId") Long companyId,
                                                                 @Param("query") String query,
                                                                 @Param("biddingDocumentState") List<String> biddingDocumentState,
                                                                 @Param("biddingPackageState") List<String> biddingPackageState,
                                                                 @Param("vendorSelectionMethod") List<String> vendorSelectionMethod,
                                                                 @Param("contractType") List<String> contractType,
                                                                 @Param("biddingType") List<String> biddingType,
                                                                 @Param("typeDocument") List<String> typeDocument,
                                                                 @Param("biddingPackageType") List<String> biddingPackageType,
                                                                 @Param("type") String type,
                                                                 @Param("full") Integer full,
                                                                 @Param("userIds") List<String> userIds,
                                                                 @Param("groups") List<String> groups,
                                                                 @Param("orgId") String orgId,
                                                                 Pageable pageable);

    @Query(value = "select distinct bpl.biddingPackageCode " +
            "from BiddingPackage bip join BiddingPackageLetter bpl " +
            "on bip.code = bpl.biddingPackageCode " +
            "where bip.companyId = :companyId " +
            "and bip.status = 1 " +
            "and bpl.status = 1 " +
//            "and bpl.state <> 'CANCELED' " +
            "and bpl.type = :type")
    List<String> listBpHadOnlyActiveLetter(@Param("companyId") Long companyId,
                                           @Param("type") String type);

    @Query(value = "select distinct bip.code " +
            "from BiddingPackage bip " +
            "where bip.companyId = :companyId " +
            "and bip.status = 1 " +
//            "and bpl.state <> 'CANCELED' " +
            "and bip.biddingType = :biddingType " +
            "and bip.state = :state " +
            "and bip.biddingPackageShortenState =:biddingPackageShortenState ")
    List<String> listBpHadOnlyActiveLetterForShortTender(@Param("companyId") Long companyId,
                                                         @Param("biddingType") String type,
                                                         @Param("state") String state,
                                                         @Param("biddingPackageShortenState") String biddingPackageShortenState);

    @Query(value = "select pa.id as biddingPackageId, " +
            " pa.code as biddingPackageCode, " +
            " pa.name as biddingPackageName,  " +
            "pa.buyerUnit as buyerUnit, " +
            "pa.state as biddingPackageState, " +
            "pa.biddingType as biddingType, " +
            "pa.vendorSelectionMethod as vendorSelectionMethod, " +
            "pa.biddingPackageType as biddingPackageType, " +
            "pa.totalAmount as totalAmount, " +
            "pa.estimatedCost as estimatedCost, " +
            "pa.estimatedCostInWord as estimatedCostInWord, " +
            "pa.packageNumber as packageNumber, " +
            "pa.prNumbers as prNumbers, " +
            "pa.executionTerm as executionTerm,  " +
            "pa.executionTimeUnit as executionTimeUnit, " +
            "pa.warrantyTerm as warrantyTerm, " +
            "pa.warrantyTimeUnit as warrantyTimeUnit, " +
            "pa.deliverTerm as deliverTerm, " +
            "pa.deliverTimeUnit as deliverTimeUnit, " +
            "pa.fundResource as fundResource, " +
            "pa.closeTime as closeTime, " +
            "pa.openTime as openTime, " +
            "pa.newCloseTime as newCloseTime, " +
            "pa.newOpenTime as newOpenTime, " +
            "pa.validityBids as validityBids, " +
            "pa.validityBidsTimeUnit as validityBidsTimeUnit, " +
            "pa.modifiedValidityBids as modifiedValidityBids, " +
            "pa.modifiedValidityBidsTimeUnit as modifiedValidityBidsTimeUnit, " +
            "pa.divisionRefNos as divisionRefNos, " +
            "pa.reason as reason, " +
            "pa.contractType as contractType  " +
            "from BiddingPackage pa join VendorSelectionPlan vsp " +
            "on pa.code = vsp.biddingPackageCode " +
            "where pa.companyId = :companyId " +
            "  and pa.status = 1 " +
            "  and vsp.status = 1 " +
            "  and vsp.vspState = 'APPROVED' " +
            "  and (((lower(pa.code)) like concat('%', lower(:query), '%') or COALESCE(:query, '#') = '#') " +
            "    or (lower(pa.name) like concat('%', lower(:query), '%') or COALESCE(:query, '#') = '#')) " +
            "  and (pa.state in (:biddingPackageState) or COALESCE(:biddingPackageState, '#') = '#') " +
            "  and (pa.biddingType in (:biddingType) or COALESCE(:biddingType, '#') = '#') " +
            "  and (pa.vendorSelectionMethod in (:vendorSelectionMethod) or COALESCE(:vendorSelectionMethod, '#') = '#') " +
            "  and (pa.contractType in (:contractType) or COALESCE(:contractType, '#') = '#') " +
            "  and (pa.biddingPackageType in (:biddingPackageType) or COALESCE(:biddingPackageType, '#') = '#') " +
            "  and pa.code not in ( " +
            "    select distinct bpl.biddingPackageCode " +
            "    from BiddingPackage bip " +
            "             join BiddingPackageLetter bpl " +
            "                  on bip.code = bpl.biddingPackageCode " +
            "    where bip.companyId = :companyId " +
            "      and bip.status = 1 " +
            "      and bpl.status = 1 " +
            "      and bpl.bplState <> 'CANCELED' " +
            "      and bpl.type = :typeLetter " +
            "      and (bip.code <> :includeBiddingPackage or COALESCE(:includeBiddingPackage, '#') = '#') " +
            ") " +
            "order by pa.createDate desc")
    Page<BpBdInterface> filterForOfferPriceLetter(@Param("companyId") Long companyId,
                                                  @Param("query") String query,
                                                  @Param("biddingPackageState") List<String> biddingPackageState,
                                                  @Param("biddingType") List<String> biddingType,
                                                  @Param("vendorSelectionMethod") List<String> vendorSelectionMethod,
                                                  @Param("contractType") List<String> contractType,
                                                  @Param("biddingPackageType") List<String> biddingPackageType,
                                                  @Param("typeLetter") String typeLetter,
                                                  @Param("includeBiddingPackage") String includeBiddingPackage,
                                                  Pageable pageable);

    @Query(value = "select pa.id as biddingPackageId, " +
            " pa.code as biddingPackageCode, " +
            " pa.name as biddingPackageName,  " +
            "pa.buyerUnit as buyerUnit, " +
            "pa.state as biddingPackageState, " +
            "pa.biddingType as biddingType, " +
            "pa.vendorSelectionMethod as vendorSelectionMethod, " +
            "pa.biddingPackageType as biddingPackageType, " +
            "pa.totalAmount as totalAmount, " +
            "pa.estimatedCost as estimatedCost, " +
            "pa.estimatedCostInWord as estimatedCostInWord, " +
            "pa.packageNumber as packageNumber, " +
            "pa.prNumbers as prNumbers, " +
            "pa.executionTerm as executionTerm,  " +
            "pa.executionTimeUnit as executionTimeUnit, " +
            "pa.warrantyTerm as warrantyTerm, " +
            "pa.warrantyTimeUnit as warrantyTimeUnit, " +
            "pa.deliverTerm as deliverTerm, " +
            "pa.deliverTimeUnit as deliverTimeUnit, " +
            "pa.fundResource as fundResource, " +
            "pa.closeTime as closeTime, " +
            "pa.openTime as openTime, " +
            "pa.newCloseTime as newCloseTime, " +
            "pa.newOpenTime as newOpenTime, " +
            "pa.validityBids as validityBids, " +
            "pa.validityBidsTimeUnit as validityBidsTimeUnit, " +
            "pa.modifiedValidityBids as modifiedValidityBids, " +
            "pa.modifiedValidityBidsTimeUnit as modifiedValidityBidsTimeUnit, " +
            "pa.divisionRefNos as divisionRefNos, " +
            "pa.reason as reason, " +
            "pa.contractType as contractType  " +
            "from BiddingPackage pa  " +
            "where pa.companyId = :companyId " +
            "   and pa.type = :type " +
            "  and pa.status = 1 " +
            "  and (((lower(pa.code)) like concat('%', lower(:query), '%') or COALESCE(:query, '#') = '#') " +
            "    or (lower(pa.name) like concat('%', lower(:query), '%') or COALESCE(:query, '#') = '#')) " +
            "  and (pa.state in (:biddingPackageState) or COALESCE(:biddingPackageState, '#') = '#') " +
            "  and (pa.biddingType in (:biddingType) or COALESCE(:biddingType, '#') = '#') " +
            "  and (pa.vendorSelectionMethod in (:vendorSelectionMethod) or COALESCE(:vendorSelectionMethod, '#') = '#') " +
            "  and (pa.contractType in (:contractType) or COALESCE(:contractType, '#') = '#') " +
            "  and (pa.biddingPackageType in (:biddingPackageType) or COALESCE(:biddingPackageType, '#') = '#') " +
            "  and pa.code not in ( " +
            "    select distinct bpl.biddingPackageCode " +
            "    from BiddingPackage bip " +
            "             join BiddingPackageLetter bpl " +
            "                  on bip.code = bpl.biddingPackageCode " +
            "    where bip.companyId = :companyId " +
            "      and bip.status = 1 " +
            "      and bpl.status = 1 " +
            "      and (bip.code <> :includeBiddingPackage or COALESCE(:includeBiddingPackage, '#') = '#') " +
            ") " +
            "order by pa.createDate desc")
    Page<BpBdInterface> filterForPurchaseRegular(@Param("companyId") Long companyId,
                                                 @Param("query") String query,
                                                 @Param("biddingPackageState") List<String> biddingPackageState,
                                                 @Param("biddingType") List<String> biddingType,
                                                 @Param("vendorSelectionMethod") List<String> vendorSelectionMethod,
                                                 @Param("contractType") List<String> contractType,
                                                 @Param("biddingPackageType") List<String> biddingPackageType,
//                                                  @Param("typeLetter") String typeLetter,
                                                 @Param("includeBiddingPackage") String includeBiddingPackage,
                                                 @Param("type") String type,
                                                 Pageable pageable);

    @Query(value = "select bip.id                              as biddingPackageId, " +
            "       bip.code                            as biddingPackageCode, " +
            "       bip.name                            as biddingPackageName, " +
            "       bip.buyerUnit                      as buyerUnit, " +
            "       bip.state                           as biddingPackageState, " +
            "       bid.state                           as biddingDocumentState, " +
            "       bid.type                   as typeDocument " +
            "from BiddingPackage bip " +
            "         join BiddingDocument bid " +
            "              on bip.code = bid.biddingCode " +
            "where bip.companyId = :companyId " +
            "  and (((lower(bip.code)) like concat('%', lower(:query), '%') or COALESCE(:query, '#') = '#') " +
            "    or (lower(bip.name) like concat('%', lower(:query), '%') or COALESCE(:query, '#') = '#')) " +
            "  and bip.status = 1 " +
            "  and bid.status = 1 " +
            "  and (bid.state in (:biddingDocumentState) or COALESCE(:biddingDocumentState, '#') = '#' )" +
            "  and (bip.state in  (:biddingPackageState) or COALESCE(:biddingPackageState, '#') = '#') " +
            "  and (bip.vendorSelectionMethod in (:vendorSelectionMethod) or COALESCE(:vendorSelectionMethod, '#') = '#') " +
            "  and (bip.biddingPackageType in (:biddingPackageType) or COALESCE(:biddingPackageType, '#') = '#') " +
            "  and (bip.contractType in (:contractType) or COALESCE(:contractType, '#') = '#') " +
            "  and (bip.biddingType in (:biddingType) or COALESCE(:biddingType, '#') = '#' ) " +
            "  and bip.code not in (select distinct bpl.biddingPackageCode " +
            "                       from BiddingPackage bip " +
            "                                join BiddingPackageLetter bpl " +
            "                                     on bip.code = bpl.biddingPackageCode " +
            "                       where bip.companyId = :companyId " +
            "                         and bip.status = 1 " +
            "                         and bpl.status = 1 " +
            "                         and bpl.state <> 'CANCELED' " +
            "                         and bpl.type = :typeLetter " +
            " ) " +
            " order by bip.createDate desc ")
    Page<BpBdInterface> filterForTenderInvitationLetter(@Param("companyId") Long companyId, @Param("query") String query,
                                                        @Param("biddingPackageState") List<String> biddingPackageState,
                                                        @Param("biddingDocumentState") List<String> biddingDocumentState,
                                                        @Param("biddingType") List<String> biddingType,
                                                        @Param("vendorSelectionMethod") List<String> vendorSelectionMethod,
                                                        @Param("contractType") List<String> contractType,
                                                        @Param("biddingPackageType") List<String> biddingPackageType,
                                                        @Param("typeLetter") String typeLetter,
                                                        Pageable pageable);

    @Query(value = "select " +
            "       ten.releaseBiddingDocumentDate as releaseBiddingDocumentDate, " +
            "       ten.closeBiddingDate as closeBiddingDate, " +
            "       ten.closeNewBiddingDate as closeNewBiddingDate, " +
            "       ten.biddingDocumentFee as biddingDocumentFee, " +
            "       ten.biddingDocumentFeeUnit as biddingDocumentFeeUnit, " +
            "       ten.id as tenderNoticeId, " +
            "       bp.code as biddingPackageCode, " +
            "       bp.name as biddingPackageName, " +
            "       bp.closeTime as closeTime, " +
            "       bp.newCloseTime as newCloseTime, " +
            "       bp.id as biddingPackageId, " +
            "       bp.vendorSelectionMethod as vendorSelectionMethod, " +
            "       bp.biddingDocumentPublish as biddingDocumentReleaseDate, " +
            "       bp.currencyCode as currencyCode, " +
            "       bp.state as biddingPackageState, " +
            "       bp.email as buyerEmail, " +
            "       bp.buyerFullName as buyerFullName, " +
            "       bp.biddingType as biddingType, " +
            "       bpv.code as biddingPackageVendorCode, " +
            "       bpv.formalName as formalName, " +
            "       bpv.shortName as shortName, " +
            "       bpv.taxIdentificationNumber as taxIdentificationNumber, " +
            "       bpv.representative as representative, " +
            "       bpv.email as email, " +
            "       bpv.phoneNumber as phoneNumber, " +
            "       bpv.state as biddingPackageVendorState, " +
            "       bpv.userId as userId, " +
            "       bpv.situation as situation, " +
            "       bpv.situationState as situationState, " +
            "       bpv.partCodes as partCodes, " +
            "       bpv.groupVersion as groupVersion," +
            "       bp.type as type " +
            "from BiddingPackage bp " +
            "   inner join BiddingPackageVendor bpv " +
            "       on bp.code = bpv.biddingPackageCode " +
            "   left join TenderNotice ten " +
            "       on bp.code = ten.biddingCode " +
            "where bp.status = 1 " +
            "  and bpv.status = 1 " +
            "  and bpv.state <> 'REJECTED' " +
            "  and bp.code = :biddingPackageCode " +
            "  and bpv.code = :vendorCode and bpv.state in (:vendorStates) " +
            "order by bp.createDate desc")
    List<PortalBiddingPackageInterface> filterPortalBiddingPackage(
            @Param("biddingPackageCode") String biddingPackageCode,
            @Param("vendorCode") String vendorCode,
            @Param("vendorStates") List<String> availableVendorState,
            Pageable pageable);


    @Query(value = "select bpi.partCode from BiddingPackageItem bpi " +
            "where bpi.status = 1 " +
            "  and bpi.biddingPackageCode = :biddingPackageCode " +
            "  and bpi.partCode is not null " +
            "  group by bpi.partCode" +
            "")
    List<String> getPartCodeByBiddingPackageCode(@Param("biddingPackageCode") String biddingPackageCode);

    Optional<BiddingPackage> findByCompanyIdAndCode(@Param("companyId") Long companyId, @Param("code") String code);

    @Query(value = "SELECT bp from BiddingPackage bp " +
            "WHERE bp.status = 1 " +
            "ORDER BY bp.createDate DESC ")
    List<BiddingPackage> getNewestBidding();

    @Query(value = "SELECT bd " +
            "from BiddingPackage bd " +
            "where bd.companyId = :companyId " +
            "and (bd.code <> :biddingPackageCode or COALESCE(:biddingPackageCode, '#') = '#' ) " +
            "and ((lower(bd.prNumbers) like concat ('%', lower(:prNumber), '%') or COALESCE(:prNumber, '#') = '#')) " +
            "and bd.state <> 'CANCEL' and bd.status = 1 ")
    List<BiddingPackage> findByPrNumberLike(Long companyId, String prNumber, String biddingPackageCode);

    @Query(value = "SELECT bd.name " +
            "from BiddingPackage bd " +
            "where bd.companyId = :companyId " +
            "and bd.code = :code " +
            "and bd.status = 1 ")
    Optional<String> getNameByCode(Long companyId, String code);

    @Query(value = "SELECT bd " +
            "from BiddingPackage bd " +
            "where bd.companyId = :companyId " +
            "and (bd.code in (:codes) or COALESCE(:codes, '#') = '#') " +
            "and bd.grantGroupId is null ")
    List<BiddingPackage> getAllByCodesNotGrantGroup(Long companyId, List<String> codes);

    @Query(value = "SELECT bd.code " +
            "from BiddingPackage bd " +
            "where bd.companyId = :companyId " +
            "and ((lower(bd.prNumbers) like concat ('%', lower(:prNumber), '%') or COALESCE(:prNumber, '#') = '#')) ")
    List<String> getCodeByPr(Long companyId, String prNumber);

    List<BiddingPackage> findAllByCompanyIdAndStatus(Long companyId, Integer status);

    @Query("""
            SELECT bd
            FROM BiddingPackage bd
            WHERE bd.status = :status
            AND bd.companyId = :companyId
            AND (
                (:code IS NOT NULL AND bd.code IN :code)
                OR (:userIds IS NOT NULL AND bd.createBy IN :userIds)
            )
            """)
    List<BiddingPackage> findAllByCompanyIdOrCodeAndStatus(
            @Param("companyId") Long companyId,
            @Param("code") List<String> code,
            @Param("status") Integer status,
            @Param("userIds") List<String> userIds
    );


    List<BiddingPackage> findAllByCompanyIdAndStateIn(Long companyId, Collection<String> states);

    @Query(value = """
            SELECT DISTINCT bp.code
            FROM ebidding_service_v2.bidding_package bp
            LEFT JOIN ebidding_service_v2.bidding_package_policy_detail bppd2
                ON bppd2.bidding_id = bp.id
            WHERE bp.company_id = :companyId
              AND bp.status = 1
              AND bp.id IN (
                    SELECT DISTINCT bp_sub.id
                    FROM ebidding_service_v2.bidding_package bp_sub
                    LEFT JOIN ebidding_service_v2.bidding_package_policy_detail bppd_sub
                        ON bppd_sub.bidding_id = bp_sub.id
                    LEFT JOIN ebidding_md_service_v2.employee e_sub
                        ON e_sub.id = bppd_sub.employee_id
                    WHERE bp_sub.company_id = :companyId
                      AND bp_sub.status = 1
                      AND (
                            bp_sub.create_by = :userId
                            OR bppd_sub.employee_id = :employeeId
                          )
                )
            """, nativeQuery = true)
    List<String> findAllUserIdsInSamePackages(@Param("companyId") Long companyId,
                                              @Param("userId") String userId,
                                              @Param("employeeId") String employeeId);

//    @Query(value = """
//            SELECT DISTINCT bp.code
//            FROM ebidding_service_v2.bidding_package bp
//            LEFT JOIN ebidding_service_v2.bidding_package_policy_detail bppd2
//                ON bppd2.bidding_id = bp.id
//            LEFT JOIN ebidding_md_service_v2.employee e2
//                ON e2.id = bppd2.employee_id
//            WHERE bp.company_id = :companyId
//              AND bp.status = 1
//              AND bp.id IN (
//                    SELECT DISTINCT bp_sub.id
//                    FROM ebidding_service_v2.bidding_package bp_sub
//                    LEFT JOIN ebidding_service_v2.bidding_package_policy_detail bppd_sub
//                        ON bppd_sub.bidding_id = bp_sub.id
//                    LEFT JOIN ebidding_md_service_v2.employee e_sub
//                        ON e_sub.id = bppd_sub.employee_id
//                    WHERE bp_sub.company_id = :companyId
//                      AND bp_sub.status = 1
//                      AND (
//                            bp_sub.create_by = :userId
//                            OR e_sub.user_id = :userId
//                          )
//                )
//            """, nativeQuery = true)
//    List<String> findAllUserIdsInSamePackages(@Param("companyId") Long companyId,
//                                              @Param("userId") String userId);


    @Query(value = "select pr " +
            "from BiddingPackage as pr " +
            "left join Share s " +
            "on s.status = 1 and ((pr.id = s.refId and s.refType = 'BiddingPackage') " +
            "or (pr.code = s.refId and s.refType = 'BiddingPackage' and :follow = 1)) " +
            "where pr.companyId = :companyId " +
            "  and pr.status = 1 " +
            "  and (" +
            "  (lower(pr.name) like concat('%', lower(:query), '%') or COALESCE(:query, '#') = '#') " +
            "  or (lower(pr.code) like concat('%', lower(:query), '%') or COALESCE(:query, '#') = '#') " +
            "  ) " +
            " and (" +
            "   ((:state IS NULL OR pr.state IN :state) " +
            "    AND (:biddingType IS NULL OR pr.biddingType IN :biddingType)) " +
            "   OR " +
            "   (COALESCE(:includeDirectPurchasePlanning, false) = true " +
            "    AND pr.biddingType in ('DIRECT_PURCHASE', 'JOINT_VENTURE', 'FRAMEWORK_AGREEMENT', 'PRE_BID_AGREEMENT', 'SIMILAR_SUPPLY_WITHIN_6_MONTHS', 'INVITE_THREE_SUPPLIERS', 'INVITE_ONE_SUPPLIER_UNDER_100M_OR_DIRECT_NEGOTIATION') " +
            "    AND pr.state = 'CONTRACT') " +
            " ) " +

            " and (COALESCE(:createdByIds, 0) = 0 OR pr.createBy IN :createdByIds) " +
            " and (:vendorSelectionMethod IS NULL OR pr.vendorSelectionMethod IN :vendorSelectionMethod) " +
            " and (:contractType IS NULL OR pr.contractType IN :contractType) " +
            " and (:biddingPackageType IS NULL OR pr.biddingPackageType IN :biddingPackageType) " +
            // Loại trừ hình thức LCNT (vd KHLCNT bỏ DIRECT_PURCHASE — mua sắm trực tiếp không qua KHLCNT)
            " and (:excludeBiddingType IS NULL OR pr.biddingType IS NULL OR pr.biddingType NOT IN :excludeBiddingType) " +
            " and (COALESCE(:filterCloseTime, 0) = 0 or (pr.filterCloseTime >= :closeTimeStart and pr.filterCloseTime <= :closeTimeEnd)) " +
            " and (COALESCE(:filterCreatedTime, 0) = 0 or (pr.createDate >= :fromDueDate and pr.createDate <= :toDueDate)) " +
            " and (:prNumbers IS NULL OR pr.prNumbers IN :prNumbers) " +
            " and (:type is null and pr.type is null or :type is not null and pr.type in :type) " +
            // Lĩnh vực mua sắm: gói có ít nhất 1 dòng hàng thuộc lĩnh vực đã chọn
            " and (:sectorFilter = 0 or exists (select 1 from BiddingPackageItem bpi where bpi.companyId = pr.companyId " +
            "      and bpi.biddingPackageCode = pr.code and bpi.shoppingSectorId in :sectorIds)) " +
            // Phòng ban: gói có ít nhất 1 YCMS (mã trong pr.prNumbers, phân tách dấu phẩy) thuộc đơn vị yêu cầu đã chọn
            " and (:deptFilter = 0 or exists (select 1 from ProcurementRequest prq where prq.companyId = pr.companyId " +
            "      and prq.requestUnitId in :departmentIds " +
            "      and concat(',', replace(pr.prNumbers, ' ', ''), ',') like concat('%,', prq.prCode, ',%'))) " +
            " AND (" +
            "    (:amountFrom IS  NULL or pr.estimatedCost >= :amountFrom)\n" +
            ") " +
            " AND (" +
            "    (:amountTo IS  NULL or pr.estimatedCost <= :amountTo)\n" +
            ") " +
            " and (" +
            "   COALESCE(:full, 0) = 1 " + // full = 1: xem tất cả
            "   OR " +
            "   (" + // full = 0: phải thỏa điều kiện bên dưới
            "     ((s.grantType = 'User' and s.grantId in (:userIds)) " +
            "     or (s.grantType = 'Group' and s.grantId in (:groups)) " +
            "     or (s.grantType = 'Org' and s.grantId like concat('/', :orgId, '/')) " +
            "     or pr.createBy in (:userIds)) " +
            "     or (:follow = 1 and :biddingPackageCodes is not null and pr.code in (:biddingPackageCodes))" +
            "   )" +
            " ) " +
        //     "or (:follow = 1 and :biddingPackageCodes is not null and pr.code in (:biddingPackageCodes)) " +
//            "and (:follow = 0 or :biddingPackageCodes is null or pr.code in (:biddingPackageCodes))" +
            " order by pr.createDate desc")
    Page<BiddingPackage> newFilter(
            @Param("companyId") Long companyId,
            @Param("query") String query,
            @Param("state") List<String> state,
            @Param("createdByIds") List<String> createdByIds,
            @Param("biddingType") List<String> biddingType,
            @Param("vendorSelectionMethod") List<String> vendorSelectionMethod,
            @Param("contractType") List<String> contractType,
            @Param("biddingPackageType") List<String> biddingPackageType,
            @Param("prNumbers") List<String> prNumbers,
//            @Param("buyerCodes") List<String> buyerCodes,
//            @Param("isCanceled") Integer isCanceled,
//            @Param("canCancel") Integer canCancel,
//            @Param("overCostEstimate") String overCostEstimate,
//            @Param("full") Integer full,
//            @Param("userIds") List<String> userIds,
//            @Param("groups") List<String> groups,
//            @Param("orgId") String orgId,
            @Param("closeTimeStart") Instant closeTimeStart,
            @Param("closeTimeEnd") Instant closeTimeEnd,
            @Param("toDueDate") Instant toDueDate,
            @Param("fromDueDate") Instant fromDueDate,
            @Param("filterCloseTime") Integer filterCloseTime,
            @Param("filterCreatedTime") Integer filterCreatedTime,

//            @Param("taxNumber") String taxNumber,
            @Param("type") List<String> type,
            @Param("amountFrom") Long amountFrom,
            @Param("amountTo") Long amountTo,
            @Param("includeDirectPurchasePlanning") Boolean includeDirectPurchasePlanning, // THÊM DÒNG NÀY
            @Param("excludeBiddingType") List<String> excludeBiddingType,
            @Param("sectorFilter") Integer sectorFilter,
            @Param("sectorIds") Collection<Long> sectorIds,
            @Param("deptFilter") Integer deptFilter,
            @Param("departmentIds") Collection<String> departmentIds,
            @Param("full") Integer full,
            @Param("userIds") List<String> userIds,
            @Param("groups") List<String> groups,
            @Param("follow") Integer follow,
            @Param("orgId") String orgId,
            @Param("biddingPackageCodes") List<String> biddingPackageCodes,
            Pageable pageable);

    @Query(value = "SELECT bd.id " +
            "from BiddingPackage bd " +
            "where bd.companyId = :companyId " +
            "and bd.status = 1" +
            "and (bd.code in (:codes) or COALESCE(:codes, '#') = '#') ")
    List<String> getAllByCodes(Long companyId, List<String> codes);

    List<BiddingPackage> findAllByStateAndCloseTimeBeforeOrCloseTimeBefore(String state, Date before1, Date before2);

    List<BiddingPackage> findAllByBiddingTypeInAndStateIn(Collection<String> biddingTypes, Collection<String> states);

    Optional<BiddingPackage> findByCodeAndCompanyId(String code, Long cid);

    Optional<BiddingPackage> findByIdAndCompanyId(String id, Long cid);

    List<BiddingPackage> findByTypeAndStateAndCloseTimeBefore(String type, String state, Date dateBefore);

    @Query("SELECT bp FROM BiddingPackage bp JOIN BiddingPackageVendor bpv ON bpv.biddingPackageCode = bp.code " +
            "WHERE bp.type = :type AND bp.state = :state AND bp.closeTime < :now AND bpv.state = 'APPROVED' AND bpv.status = :status")
    List<BiddingPackage> findByTypeAndStateAndCloseTimeBeforeWithApprovedVendor(
            @Param("type") String type,
            @Param("state") String state,
            @Param("now") Date now,
            @Param("status") Integer status
    );

    @Query("select distinct bp.code from BiddingPackage bp " +
            "join BiddingPackagePolicy bpp on bp.id = bpp.biddingId " +
            "join BiddingPackagePolicyDetail bppd on bpp.id = bppd.biddingPackagePolicyId")
    List<String> getBiddingAssignedToMe(String employeeId);
}
