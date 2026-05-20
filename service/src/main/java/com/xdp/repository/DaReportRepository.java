package com.xdp.repository;

import com.xdp.lib.repo.BaseRepo;
import com.xdp.model.DocumentAppraisalReport;
import org.apache.ibatis.annotations.Param;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

@Repository
public interface DaReportRepository extends BaseRepo<DocumentAppraisalReport, Long> {
    Optional<DocumentAppraisalReport> findByCompanyIdAndIdAndStatus
            (Long companyId, Long documentAppraisalReportId, int status);
    List<DocumentAppraisalReport> findByBiddingPackageCodeIn
            (List<String> biddingPackageCode);
    Optional<DocumentAppraisalReport> findByBiddingPackageCode
            (String biddingPackageCode);


    @Query(value = "select DISTINCT dar " +
            "from DocumentAppraisalReport as dar " +
            "left join Share s " +
            "on s.status = 1 and  ((" +
//            "dar.id = s.refId and " +
            "s.refType = 'DocumentAppraisalReport') or (dar.biddingPackageCode = s.refId and s.refType = 'BiddingPackage' and :follow = 1)) " +
            "where dar.companyId = :companyId " +
            "  and dar.status = 1 " +
            "  and ((lower(dar.biddingPackageCode) like concat('%', lower(:query), '%') or COALESCE(:query, '#') = '#') " +
            "    or (lower(dar.biddingPackageName) like concat('%', lower(:query), '%') or COALESCE(:query, '#') = '#') " +
            "    ) " +
            "  and (dar.biddingPackageCode in (:biddingPackageCode) or COALESCE(:biddingPackageCode, '#') = '#') " +
            "  and (dar.darState in (:darState) or COALESCE(:darState, '#') = '#') " +
            "  and (dar.type in (:type) or COALESCE(:type, '#') = '#') " +
            "  and (dar.vendorSelectionMethod in (:vendorSelectionMethod) or COALESCE(:vendorSelectionMethod, '#') = '#') " +
            "  and (dar.biddingType in (:biddingType) or COALESCE(:biddingType, '#') = '#') " +
            "  and (dar.contractType in (:contractType) or COALESCE(:contractType, '#') = '#') " +
            "  and (:fromEmpty = 1 or dar.createDate >= :from) " +
            "  and (:toEmpty = 1 or dar.createDate <= :to) " +
            "  and (dar.createBy in (:userIds) or COALESCE(:full, 0) = 1 )"+
            "  and ((s.grantType = 'User' and s.grantId in (:userIds)) " +
            "      or (s.grantType = 'Group' and s.grantId in (:groups)) " +
            "      or (s.grantType = 'Org' and s.grantId like concat('/', :orgId, '/')) " +
            "      or dar.createBy in (:userIds) or COALESCE(:full, 0) = 1) " +
            "or (:follow = 1 and :biddingPackageCodes is not null and dar.biddingPackageCode in (:biddingPackageCodes))" +
            "order by dar.createDate desc")
    Page<DocumentAppraisalReport> filter(@Param("companyId") Long companyId,
                                         @Param("query") String query,
                                         @Param("biddingPackageCode") List<String> biddingPackageCode,
                                         @Param("darState") List<String> darState,
                                         @Param("type") List<String> type,
                                         @Param("vendorSelectionMethod") List<String> vendorSelectionMethod,
                                         @Param("biddingType") List<String> biddingType,
                                         @Param("contractType") List<String> contractType,
                                         @Param("from") Instant from,
                                         @Param("fromEmpty") Integer fromEmpty,
                                         @Param("to") Instant to,
                                         @Param("toEmpty") Integer toEmpty,
                                         @Param("full") Integer full,
                                         @Param("userIds") List<String> userIds,
                                         @Param("groups") List<String> groups,
                                         @Param("follow") int follow,
                                         @Param("orgId") String orgId,
                                         @Param("biddingPackageCodes") List<String> biddingPackageCodes,
                                         Pageable pageable);

    boolean existsByCompanyIdAndBiddingPackageCodeAndDarStateNotAndStatusAndType
            (Long companyId, String biddingPackageCode, String state, int status, String type);

    List<DocumentAppraisalReport> findByCompanyIdAndBiddingPackageCodeAndStatusAndDarStateNot
            (Long companyId, String biddingPackageCode, int status, String state);


    Optional<DocumentAppraisalReport>findByCompanyIdAndStatusAndProcessInstanceId(Long cid, Integer status, Long pid);
}
