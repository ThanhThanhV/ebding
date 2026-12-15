package com.xdp.repository;

import com.xdp.lib.repo.BaseRepo;
import com.xdp.model.VendorSelectionPlan;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

@Repository
public interface VendorSelectionPlanRepository extends BaseRepo<VendorSelectionPlan, Long> {
    @Query(value = "select DISTINCT vsp " +
            "from VendorSelectionPlan vsp " +
            "left join Share s " +
            "on s.status = 1 and  (" +
            "   (vsp.id = cast(s.refId as long) and s.refType = 'VendorSelectionPlan') " +
            "   or (vsp.biddingPackageCode = s.refId and s.refType = 'BiddingPackage' and :follow = 1) " +
            ") " +
            "where vsp.companyId = :companyId " +
            "and vsp.status = 1 " +
            "  and (((lower(vsp.biddingPackageCode)) like concat('%', lower(:query), '%') or COALESCE(:query, '#') = '#') " +
            "    or (lower(vsp.biddingPackageName) like concat('%', lower(:query), '%') or COALESCE(:query, '#') = '#')) " +
            "  and (vsp.vspState in (:vspState) or COALESCE(:vspState, '#') = '#') " +
            "  and (vsp.biddingType in (:biddingType) or COALESCE(:biddingType, '#') = '#') " +
            "  and (vsp.biddingType <> 'DIRECT_NEGOTIATE_LESS_50') " +
            "  and (vsp.vendorSelectionMethod in (:vendorSelectionMethod) or COALESCE(:vendorSelectionMethod, '#') = '#') " +
            "  and (vsp.contractType in (:contractType) or COALESCE(:contractType, '#') = '#') " +
            "  and ((s.grantType = 'User' and s.grantId in (:userIds)) " +
            "       or (s.grantType = 'Group' and s.grantId in (:groups)) " +
            "       or (s.grantType = 'Org' and s.grantId like concat('/', :orgId, '/')) " +
            "      or vsp.createBy in (:userIds) or COALESCE(:full, 0) = 1) " +
            "order by vsp.createDate desc")
    Page<VendorSelectionPlan> filter(@Param("companyId") Long companyId,
                                     @Param("query") String query,
                                     @Param("vspState") List<String> vspState,
                                     @Param("biddingType") List<String> biddingType,
                                     @Param("vendorSelectionMethod") List<String> vendorSelectionMethod,
                                     @Param("contractType") List<String> contractType,
                                     @Param("full") Integer full,
                                     @Param("userIds") List<String> userIds,
                                     @Param("groups") List<String> groups,
                                     @Param("follow") int follow,
                                     @Param("orgId") String orgId,
                                     Pageable pageable);

    Optional<VendorSelectionPlan> findByCompanyIdAndIdAndStatus(Long companyId, Long id , Integer status);
    Optional<VendorSelectionPlan> findByCompanyIdAndBiddingPackageCodeAndStatusAndVspStateNot(
            Long companyId, String id , Integer status, String vspState);
    Optional<VendorSelectionPlan> findByBiddingPackageCodeAndStatus(String id , Integer status);
    List<VendorSelectionPlan> findByBiddingPackageCodeInAndVspState(List<String> code, String state);
    List<VendorSelectionPlan> findByAppraisalIdInAndVspState(List<Long> appraisalIdIn, String state);
    Optional<VendorSelectionPlan> findByBiddingPackageCodeAndVspState(String code, String state);
    List<VendorSelectionPlan> findByBiddingPackageCodeAndStatusAndCompanyId(String id , Integer status,Long companyId);

    Optional<VendorSelectionPlan> findById(Long id);

    Optional<VendorSelectionPlan> findByIdAndStatusAndVspStateIn(Long id, int status, List<String> states);
    boolean existsByCompanyIdAndBiddingPackageCodeAndVspStateNotAndStatus(
            Long companyId, String biddingPackageCode, String state, int status);

    boolean existsByCompanyIdAndBiddingPackageCodeAndVspStateAndStatus(
            Long companyId, String biddingPackageCode, String state, int status);

    boolean existsByCompanyIdAndBiddingPackageCodeAndStateInAndStatus(
            Long companyId, String biddingPackageCode, List<String> states, int status);

    @Query(value = "select vsp " +
            "from VendorSelectionPlan vsp " +
            "where vsp.companyId = :companyId " +
            "and vsp.biddingPackageCode = :biddingPackageCode " +
            "and vsp.vspState <> :vspState " +
            "and vsp.status = :status ")
    Optional<VendorSelectionPlan> findActiveOne(
            @Param("companyId") Long companyId,
            @Param("biddingPackageCode") String biddingPackageCode,
            @Param("vspState") String vspState,
            @Param("status") int status);

    List<VendorSelectionPlan> findByCompanyIdAndBiddingPackageCode(Long companyId, String biddingPackageCode);
    @Query(value = "select count(1) " +
            "from VendorSelectionPlan vsp " +
            "inner join AprraisalVendorSelectionPlan avsp " +
            "on vsp.appraisalId = avsp.id " +
            "where vsp.companyId = :companyId " +
            "and vsp.biddingPackageCode = :biddingPackageCode " +
            "and vsp.vspState = :state and avsp.avspState = :state " +
            "and vsp.status = :status ")
    Integer countByBothStateVspAndAvspState(
            @Param("companyId") Long companyId,
            @Param("biddingPackageCode") String biddingPackageCode,
            @Param("state") String state,
            @Param("status") Integer status);

    Optional<VendorSelectionPlan> findByCompanyIdAndStatusAndId(Long cid, Integer status , Long id);

    @Query(value = "SELECT DISTINCT vsp, avsp.avspState, bp.state " +
            "FROM VendorSelectionPlan vsp " +
                   "left join Share s " +
                   "on s.status = 1 and  (" +
                   "   (vsp.id = cast(s.refId as long) and s.refType = 'VendorSelectionPlan') " +
                   "   or (vsp.biddingPackageCode = s.refId and s.refType = 'BiddingPackage' and :follow = 1) " +
                   ") " +
            "JOIN BiddingPackage bp on vsp.biddingPackageCode = bp.code " +
            "left JOIN AprraisalVendorSelectionPlan avsp ON vsp.appraisalId = avsp.id " +
            "WHERE vsp.companyId = :companyId " +
            "AND (:biddingCodes IS NULL OR vsp.biddingPackageCode IN :biddingCodes) " +
            "AND (:states IS NULL OR vsp.vspState IN :states) " +
            "AND (:biddingTypes IS NULL OR vsp.biddingType IN :biddingTypes) " +
            "AND (:filterPackageCodes IS NULL OR vsp.biddingPackageCode IN :filterPackageCodes) " +
            "AND (:filterCreatedByIds IS NULL OR vsp.createBy IN :filterCreatedByIds) " +
            "AND (vsp.createDate >= :fromDate OR COALESCE(:fromDate, vsp.createDate) = vsp.createDate) " +
            "AND (vsp.createDate <= :toDate OR COALESCE(:toDate, vsp.createDate) = vsp.createDate) " +
            "AND (:amountFrom IS NULL OR vsp.estimateCost >= :amountFrom) " +
            "AND (:amountTo IS NULL OR vsp.estimateCost <= :amountTo) " +
            "AND (:sectorFilter = 0 OR EXISTS (SELECT 1 FROM BiddingPackageItem bpi WHERE bpi.companyId = vsp.companyId " +
            "     AND bpi.biddingPackageCode = vsp.biddingPackageCode AND bpi.shoppingSectorId IN :sectorIds)) " +
            "AND (((lower(vsp.biddingPackageCode)) like concat('%', lower(:search), '%') or COALESCE(:search, '#') = '#') " +
            "    or (lower(vsp.biddingPackageName) like concat('%', lower(:search), '%') or COALESCE(:search, '#') = '#'))" +
     "  and ((s.grantType = 'User' and s.grantId in (:userIds)) " +
             "       or (s.grantType = 'Group' and s.grantId in (:groups)) " +
             "       or (s.grantType = 'Org' and s.grantId like concat('/', :orgId, '/')) " +
             "      or vsp.createBy in (:userIds) or COALESCE(:full, 0) = 1)" +
            "OR (:follow = 1 AND :biddingPackageCodes IS NOT NULL AND vsp.biddingPackageCode IN (:biddingPackageCodes))" +
             "order by vsp.createDate desc")
    Page<Object[]> search(@Param("companyId") Long companyId,
                          @Param("states") List<String> states,
                          @Param("biddingCodes") List<String> biddingCodes,
                          @Param("biddingTypes") List<String> biddingTypes,
                          @Param("search") String search,
                          @Param("full") Integer full,
                          @Param("userIds") List<String> userIds,
                          @Param("groups") List<String> groups,
                          @Param("follow") int follow,
                          @Param("orgId") String orgId,
                          @Param("biddingPackageCodes") List<String> biddingPackageCodes,
                          @Param("filterPackageCodes") List<String> filterPackageCodes,
                          @Param("filterCreatedByIds") List<String> filterCreatedByIds,
                          @Param("fromDate") Instant fromDate,
                          @Param("toDate") Instant toDate,
                          @Param("amountFrom") Long amountFrom,
                          @Param("amountTo") Long amountTo,
                          @Param("sectorFilter") Integer sectorFilter,
                          @Param("sectorIds") java.util.Collection<Long> sectorIds,
                          Pageable pageable);

}
