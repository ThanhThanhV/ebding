package com.xdp.repository;

import com.xdp.lib.repo.BaseRepo;
import com.xdp.model.BiddingPackageLetter;
import com.xdp.model.BiddingReport;
import com.xdp.model.BidsOpenReport;
import org.apache.ibatis.annotations.Param;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

@Repository
public interface BiddingReportRepository extends BaseRepo<BiddingReport, Long> {
    @Query(value = "select DISTINCT br " +
            "from BiddingReport as br " +
            "left join Share s " +
            "on s.status = 1 and ((" +
//            "br.id = s.refId and " +
            "s.refType = 'BiddingReport') or (br.biddingPackageCode = s.refId and s.refType = 'BiddingPackage' and :follow = 1)) " +
            "where br.companyId = :companyId " +
            "  and br.status = 1 " +
            "  and ((lower(br.biddingPackageCode) like concat('%', lower(:query), '%') or COALESCE(:query, '#') = '#') " +
            "    or (lower(br.biddingPackageName) like concat('%', lower(:query), '%') or COALESCE(:query, '#') = '#') " +
            "    or (lower(br.code) like concat('%', lower(:query), '%') or COALESCE(:query, '#') = '#') " +
            "    ) " +
            "  and (br.biddingPackageCode in (:biddingPackageCode) or COALESCE(:biddingPackageCode, '#') = '#') " +
            "  and (br.brState in (:brState) or COALESCE(:brState, '#') = '#') " +
            "  and (br.type in (:type) or COALESCE(:type, '#') = '#') " +
            "  and (br.vendorSelectionMethod in (:vendorSelectionMethod) or COALESCE(:vendorSelectionMethod, '#') = '#') " +
            "  and (br.biddingType in (:biddingType) or COALESCE(:biddingType, '#') = '#') " +
            "  and (br.contractType in (:contractType) or COALESCE(:contractType, '#') = '#') " +
            "  and (br.createDate >= :from or COALESCE(:from, '1970-01-01 17:01:14.0000000') = '1970-01-01 17:01:14.0000000') " +
            "  and (br.createDate <= :to or COALESCE(:to, '1970-01-01 17:01:14.0000000') = '1970-01-01 17:01:14.0000000') " +
            "  and ((s.grantType = 'User' and s.grantId in (:userIds)) " +
            "      or (s.grantType = 'Group' and s.grantId in (:groups)) " +
            "      or (s.grantType = 'Org' and s.grantId like concat('/', :orgId, '/')) " +
            "      or br.createBy in (:userIds) or COALESCE(:full, 0) = 1) " +
            "or (:follow = 1 and :biddingPackageCodes is not null and br.biddingPackageCode in (:biddingPackageCodes))" +
            "order by br.createDate desc")
    Page<BiddingReport> filter(@Param("companyId") Long companyId,
                               @Param("query") String query,
                               @Param("biddingPackageCode") List<String> biddingPackageCode,
                               @Param("brState") List<String> brState,
                               @Param("type") List<String> type,
                               @Param("vendorSelectionMethod") List<String> vendorSelectionMethod,
                               @Param("biddingType") List<String> biddingType,
                               @Param("contractType") List<String> contractType,
                               @Param("from") Instant from,
                               @Param("to") Instant to,
                               @Param("full") Integer full,
                               @Param("userIds") List<String> userIds,
                               @Param("groups") List<String> groups,
                               @Param("follow") int follow,
                               @Param("orgId") String orgId,
                               @Param("biddingPackageCodes") List<String> biddingPackageCodes,
                               Pageable pageable);



    @Query(value = "select br.code " +
            "from BiddingReport as br " +
            "where br.companyId = :companyId " +
            "  and br.status = 1 " +
            "  and (br.type in (:type) or COALESCE(:type, '#') = '#') " +
            "order by br.createDate desc")
    String getLastCodeByType(@Param("companyId") Long companyId, @Param("type") String type);

    BiddingReport findTopByCompanyIdAndTypeAndStatusOrderByCreateDateDesc(Long companyId, String type, int entityActive);

    Optional<BiddingReport> findByCompanyIdAndIdAndStatus(Long companyId, Long id, int status);

    boolean existsByCompanyIdAndBiddingPackageCodeAndBrStateNotAndStatusAndType(
            Long companyId, String biddingPackageCode, String brState, int status, String type);

    Optional<BiddingReport> findTopByBiddingPackageCodeAndTypeInAndStatusOrderByCreateDateDesc(
            String biddingPackageCode, List<String> types, int status);
    Optional<BiddingReport> findByBiddingPackageCode(String biddingPackageCode);
    List<BiddingReport> findByBiddingPackageCodeIn(List<String> biddingPackageCode);

    List<BiddingReport> findByBiddingPackageCodeAndTypeInAndStatusOrderByCreateDateDesc(
            String biddingPackageCode, List<String> types, int status);

    List<BiddingReport> findByBiddingPackageCodeAndTypeInAndStatusAndBrStateNot(
            String biddingPackageCode, List<String> types, int status, String brState);

    boolean existsByCompanyIdAndBiddingPackageCodeAndTypeAndBrStateInAndStatus(
            Long companyId, String biddingPackageCode, String type, List<String> brState, int status);

    @Query(value = "select br.id " +
            "from BiddingReport as br " +
            "where br.companyId = :companyId " +
            "  and br.biddingPackageCode = :biddingPackageCode " +
            "  and br.status = :status " +
            "  and br.type = :type " +
            "  and br.brState in (:brState) " +
            "order by br.createDate desc")
    List<String> getIdByCompanyIdAndBiddingPackageCodeAndTypeAndBrStateInAndStatus(
            Long companyId, String biddingPackageCode, String type, List<String> brState, int status);

    Optional<BiddingReport> findByCompanyIdAndStatusAndProcessInstanceId(Long cid, Integer status, Long pid);

    boolean existsByCode(String newCode);
}
