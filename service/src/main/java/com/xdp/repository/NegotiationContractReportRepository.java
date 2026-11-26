package com.xdp.repository;

import com.xdp.lib.repo.BaseRepo;
import com.xdp.model.NegotiationContractReport;
import org.apache.ibatis.annotations.Param;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.Set;


@Repository
public interface NegotiationContractReportRepository extends JpaRepository<NegotiationContractReport, Long>, BaseRepo<NegotiationContractReport, Long> {
    List<NegotiationContractReport> findByTypeAndBiddingCodeAndStatus(String type, String biddingCode, int status);

    List<NegotiationContractReport> findByTypeAndBiddingCodeAndBiddingStateNotInAndStatusAndTaskIsNull(String type, String biddingCode, Set<String> state, int status);

    List<NegotiationContractReport> findByTypeAndBiddingCodeAndBiddingStateInAndStatusAndTaskIsNull(String type, String biddingCode, Set<String> state, int status);

    List<NegotiationContractReport> findByBiddingCode(String biddingCode);
    List<NegotiationContractReport> findByBiddingCodeIn(List<String> biddingCode);

    List<NegotiationContractReport> findByBiddingCodeAndCompanyId(String biddingPackageCode, Long companyId);
    /** Toàn bộ biên bản của công ty — dùng đổi xuất xứ id cũ sang tên (ItemCatalogMigrationService). */
    List<NegotiationContractReport> findAllByCompanyId(Long companyId);
    List<NegotiationContractReport> findByBiddingCodeAndCompanyIdAndType(String biddingPackageCode, Long companyId, String type);

    List<NegotiationContractReport> findByBiddingCodeAndCompanyIdAndBiddingState(String biddingCode, Long companyId, String biddingState);

    List<NegotiationContractReport> findByTypeInAndBiddingCodeAndBiddingStateInAndStatusAndTaskIsNull(List<String> type, String biddingCode, Set<String> state, int status);

    List<NegotiationContractReport> findByTypeAndBiddingCodeAndBiddingStateInAndStatusAndTaskIsNullOrderByCreateDateDesc(String type, String biddingCode, Set<String> state, int status);

    List<NegotiationContractReport> findByTypeAndBiddingCodeAndBiddingStateNotInAndStatusAndTaskIsNullOrderByCreateDateDesc(String type, String biddingCode, Set<String> state, int status);

    Optional<NegotiationContractReport> findByCompanyIdAndStatusAndId(Long cid, Integer status, Long id);


    @Query(value = "select DISTINCT br " +
            "from NegotiationContractReport as br " +
            "left join Share s " +
            "on s.status = 1 and  ((" +
//            "br.id = s.refId and " +
            "s.refType = 'NegotiationContractReport') or (br.biddingCode = s.refId and s.refType = 'BiddingPackage' and :follow = 1)) " +
            "where br.companyId = :companyId " +
            "  and br.status = 1 " +
            "  and ((lower(br.biddingCode) like concat('%', lower(:letter), '%') or COALESCE(:letter, '#') = '#') " +
            "    or (lower(br.biddingName) like concat('%', lower(:letter), '%') or COALESCE(:letter, '#') = '#') " +
            "    ) " +
            "  and (br.biddingCode = :biddingCode or COALESCE(:biddingCode, '#') = '#') " +
            "  and (br.biddingState in (:state) or COALESCE(:state, '#') = '#') " +
            "  and (br.type = :type or COALESCE(:type, '#') = '#') " +
            "  and (br.vendorSelectionMethod in (:vendorSelectionMethod) or COALESCE(:vendorSelectionMethod, '#') = '#') " +
            "  and (br.vendorSelectionType in (:vendorSelectionType) or COALESCE(:vendorSelectionType, '#') = '#') " +
            "  and ((s.grantType = 'User' and s.grantId in (:userIds)) " +
            "      or (s.grantType = 'Group' and s.grantId in (:groups)) " +
            "      or (s.grantType = 'Org' and s.grantId like concat('/', :orgId, '/')) " +
            "      or br.createBy in (:userIds) or COALESCE(:full, 0) = 1) " +
            "or (:follow = 1 and :biddingPackageCode is not null and br.biddingCode in (:biddingPackageCode))" +
            "order by br.createDate desc")
    Page<NegotiationContractReport> filter(@Param("companyId") Long companyId,
                                           @Param("letter") String letter,
                                           @Param("biddingCode") String biddingCode,
                                           @Param("state") List<String> state,
                                           @Param("type") String type,
                                           @Param("vendorSelectionMethod") List<String> vendorSelectionMethod,
                                           @Param("vendorSelectionType") List<String> vendorSelectionType,
                                           @Param("full") Integer full,
                                           @Param("userIds") List<String> userIds,
                                           @Param("groups") List<String> groups,
                                           @Param("follow") int follow,
                                           @Param("orgId") String orgId,
                                           @Param("biddingPackageCode") List<String> biddingPackageCode,
                                           Pageable pageable);

    @Query(value = "select DISTINCT br " +
            "from NegotiationContractReport as br " +
            "join BiddingPackage bp " +
            "on br.biddingCode = bp.code " +
            "and bp.type = 'PURCHASE_REGULAR' " +
            "where br.companyId = :companyId " +
            "  and br.status = 1 " +
            "  and ((lower(br.biddingCode) like concat('%', lower(:letter), '%') or COALESCE(:letter, '#') = '#') " +
            "    or (lower(br.biddingName) like concat('%', lower(:letter), '%') or COALESCE(:letter, '#') = '#') " +
            "    ) " +
            "  and (br.biddingCode = :biddingCode or COALESCE(:biddingCode, '#') = '#') " +
            "  and (br.biddingState in (:state) or COALESCE(:state, '#') = '#') " +
            "  and (br.type = :type or COALESCE(:type, '#') = '#') " +
            "  and (br.vendorSelectionMethod in (:vendorSelectionMethod) or COALESCE(:vendorSelectionMethod, '#') = '#') " +
            "  and (br.vendorSelectionType in (:vendorSelectionType) or COALESCE(:vendorSelectionType, '#') = '#') " +
            "order by br.createDate desc")
    Page<NegotiationContractReport> filterForPurchaseRegular(@Param("companyId") Long companyId,
                                                             @Param("letter") String letter,
                                                             @Param("biddingCode") String biddingCode,
                                                             @Param("state") List<String> state,
                                                             @Param("type") String type,
                                                             @Param("vendorSelectionMethod") List<String> vendorSelectionMethod,
                                                             @Param("vendorSelectionType") List<String> vendorSelectionType,
//                                           @Param("full") Integer full,
//                                           @Param("userIds") List<String> userIds,
//                                           @Param("groups") List<String> groups,
//                                           @Param("follow") int follow,
//                                           @Param("orgId") String orgId,
                                                             Pageable pageable);

    Optional<NegotiationContractReport> findByIdAndBiddingStateInAndStatus(Long id, Set<String> states, int status);

    Optional<NegotiationContractReport> findByIdAndBiddingStateNotInAndStatus(Long id, Set<String> states, int status);

    List<NegotiationContractReport> findByCompanyIdAndBiddingCodeAndStatusAndBiddingStateNotIn
            (Long companyId, String biddingCode, int status, Set<String> state);

    List<NegotiationContractReport> findByCompanyIdAndStatusAndTypeAndTaskIsNullAndBiddingStateNotIn(Long companyId, int status, String type, Set<String> state);

    List<NegotiationContractReport> findByCompanyIdAndTypeAndTaskIsNullAndStatus(Long companyId, String type, int status);

}