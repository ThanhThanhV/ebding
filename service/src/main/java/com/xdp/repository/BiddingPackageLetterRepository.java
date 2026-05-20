package com.xdp.repository;

import com.xdp.lib.repo.BaseRepo;
import com.xdp.model.BiddingPackageLetter;
import org.apache.ibatis.annotations.Param;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

@Repository
public interface BiddingPackageLetterRepository extends BaseRepo<BiddingPackageLetter, Long> {
    @Query(value = "select DISTINCT bpl " +
            "from BiddingPackageLetter as bpl " +
            "join BiddingPackage as bp " +
            "on bpl.biddingPackageCode = bp.code " +
            "and bp.type is null " +
            "left join Share s " +
            "on s.status = 1 and  ((" +
//            "bpl.id = s.refId and " +
            "s.refType = 'BiddingPackageLetter') or (bpl.biddingPackageCode = s.refId and s.refType = 'BiddingPackage' and :follow = 1)) " +
            "where bpl.companyId = :companyId " +
            "  and bpl.status = 1 " +
            "  and ((lower(bpl.description) like concat('%', lower(:query), '%') or COALESCE(:query, '#') = '#') " +
            "    or (lower(bpl.code) like concat('%', lower(:query), '%') or COALESCE(:query, '#') = '#') " +
            "    ) " +
            "  and (bpl.biddingPackageCode in (:biddingPackageCode) or COALESCE(:biddingPackageCode, '#') = '#') " +
            "  and (bpl.bplState in (:bplState) or COALESCE(:bplState, '#') = '#') " +
            "  and (bpl.type in (:type) or COALESCE(:type, '#') = '#') " +
            "  and (:fromEmpty = 1 or bpl.createDate >= :from) " +
            "  and (:toEmpty = 1 or bpl.createDate <= :to) " +
            "  and ((s.grantType = 'User' and s.grantId in (:userIds)) " +
            "      or (s.grantType = 'Group' and s.grantId in (:groups)) " +
            "      or (s.grantType = 'Org' and s.grantId like concat('/', :orgId, '/')) " +
            "      or bpl.createBy in (:userIds) or COALESCE(:full, 0) = 1) " +
            "or (:follow = 1 and :biddingPackageCodes is not null and bpl.biddingPackageCode in (:biddingPackageCodes))" +
            "order by bpl.createDate desc")
    Page<BiddingPackageLetter> filter(@Param("companyId") Long companyId,
                                      @Param("query") String query,
                                      @Param("biddingPackageCode") List<String> biddingPackageCode,
                                      @Param("bplState") List<String> bplState,
                                      @Param("type") List<String> type,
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

    @Query(value = "select DISTINCT bpl " +
            "from BiddingPackageLetter as bpl " +
            "left join BiddingPackage s " +
            "on s.code = bpl.biddingPackageCode " +
            "where bpl.companyId = :companyId " +
            "   and s.type in :typeBiddingPackage " +
            "  and bpl.status = 1 " +
            "  and ((lower(bpl.description) like concat('%', lower(:query), '%') or COALESCE(:query, '#') = '#') " +
            "    or (lower(bpl.code) like concat('%', lower(:query), '%') or COALESCE(:query, '#') = '#') " +
            "    ) " +
            "  and (bpl.biddingPackageCode in (:biddingPackageCode) or COALESCE(:biddingPackageCode, '#') = '#') " +
            "  and (bpl.bplState in (:bplState) or COALESCE(:bplState, '#') = '#') " +
            "  and (bpl.type in (:type) or COALESCE(:type, '#') = '#') " +
            "  and (:fromEmpty = 1 or bpl.createDate >= :from) " +
            "  and (:toEmpty = 1 or bpl.createDate <= :to) " +
//            "  and ((s.grantType = 'User' and s.grantId in (:userIds)) " +
//            "      or (s.grantType = 'Group' and s.grantId in (:groups)) " +
//            "      or (s.grantType = 'Org' and s.grantId like concat('/', :orgId, '/')) " +
//            "      or bpl.createBy in (:userIds) or COALESCE(:full, 0) = 1) " +
            "order by bpl.createDate desc")
    Page<BiddingPackageLetter> filterForPurchaseRegular(@Param("companyId") Long companyId,
                                                        @Param("query") String query,
                                                        @Param("biddingPackageCode") List<String> biddingPackageCode,
                                                        @Param("bplState") List<String> bplState,
                                                        @Param("type") List<String> type,
                                                        @Param("from") Instant from,
                                                        @Param("fromEmpty") Integer fromEmpty,
                                                        @Param("to") Instant to,
                                                        @Param("toEmpty") Integer toEmpty,
//                                      @Param("full") Integer full,
//                                      @Param("userIds") List<String> userIds,
//                                      @Param("groups") List<String> groups,
//                                      @Param("follow") int follow,
//                                      @Param("orgId") String orgId,
                                                        @Param("typeBiddingPackage") List<String> typeBiddingPackage,
                                                        Pageable pageable);

    @Query(value = "select DISTINCT bpl " +
            "from BiddingPackageLetter as bpl " +
            "left join Share s " +
            "on s.status = 1 and  ((" +
//            "bpl.id = s.refId and " +
            "s.refType = 'BiddingPackageLetter') or (bpl.biddingPackageCode = s.refId and s.refType = 'BiddingPackage' and :follow = 1)) " +
            "where bpl.companyId = :companyId " +
            "  and bpl.status = 1 " +
            "  and ((lower(bpl.description) like concat('%', lower(:query), '%') or COALESCE(:query, '#') = '#') " +
            "    or (lower(bpl.code) like concat('%', lower(:query), '%') or COALESCE(:query, '#') = '#') " +
            "    ) " +
            "  and (bpl.biddingPackageCode in (:biddingPackageCode) or COALESCE(:biddingPackageCode, '#') = '#') " +
            "  and (bpl.bplState in (:bplState) or COALESCE(:bplState, '#') = '#') " +
            "  and (bpl.type in (:type) or COALESCE(:type, '#') = '#') " +
            "  and (:fromEmpty = 1 or bpl.createDate >= :from) " +
            "  and (:toEmpty = 1 or bpl.createDate <= :to) " +
            "  and ((s.grantType = 'User' and s.grantId in (:userIds)) " +
            "      or (s.grantType = 'Group' and s.grantId in (:groups)) " +
            "      or (s.grantType = 'Org' and s.grantId like concat('/', :orgId, '/')) " +
            "      or bpl.createBy in (:userIds) or COALESCE(:full, 0) = 1) " +
            "order by bpl.createDate desc")
    Page<BiddingPackageLetter> filterV2(@Param("companyId") Long companyId,
                                        @Param("query") String query,
                                        @Param("biddingPackageCode") List<String> biddingPackageCode,
                                        @Param("bplState") List<String> bplState,
                                        @Param("type") List<String> type,
                                        @Param("from") Instant from,
                                        @Param("fromEmpty") Integer fromEmpty,
                                        @Param("to") Instant to,
                                        @Param("toEmpty") Integer toEmpty,
                                        @Param("full") Integer full,
                                        @Param("userIds") List<String> userIds,
                                        @Param("groups") List<String> groups,
                                        @Param("follow") int follow,
                                        @Param("orgId") String orgId,
                                        Pageable pageable);

    Optional<BiddingPackageLetter> findByCompanyIdAndIdAndStatus(Long companyId, Long id, int status);

    boolean existsByCompanyIdAndBiddingPackageCodeAndStatusAndBplStateNotAndType
            (Long companyId, String biddingPackageCode, int status, String bplstate, String type);

    Optional<BiddingPackageLetter> findByCompanyIdAndBiddingPackageCodeAndStatusAndBplStateNotAndType
            (Long companyId, String biddingPackageCode, int status, String bplstate, String type);

    @Query(value = "select bpl " +
            "from BiddingPackageLetter bpl " +
            "where bpl.companyId = :companyId " +
            "and bpl.type = :type " +
            "and bpl.biddingPackageCode = :biddingPackageCode " +
            "and bpl.status =  1 " +
            "order by bpl.createDate desc ")
    List<BiddingPackageLetter> filterExtensionLetter(@Param("companyId") Long companyId,
                                                     @Param("biddingPackageCode") String biddingPackageCode,
                                                     @Param("type") String type);

    List<BiddingPackageLetter> findAllByCompanyIdAndBiddingPackageCodeAndStatusAndType
            (Long companyId, String biddingPackageCode, int status, String type);

    @Query(value = "select bpl " +
            "from BiddingPackageLetter bpl " +
            "where bpl.companyId = :companyId " +
            "and bpl.biddingPackageCode = :biddingPackageCode " +
            "and bpl.status = 1 " +
            "and bpl.type = 'EXTENSION_LETTER' " +
            "and bpl.bplState = 'APPROVED' " +
            "order by bpl.createDate desc ")
    List<BiddingPackageLetter> filterApprovedExtensionLetter(@Param("companyId") Long companyId,
                                                             @Param("biddingPackageCode") String biddingPackageCode);

    List<BiddingPackageLetter> findByCompanyIdAndBiddingPackageCodeAndBplStateAndTypeAndStatusOrderByCreateDateAsc
            (Long companyId, String biddingPackageCode, String bplstate, String type, int status);

    List<BiddingPackageLetter> findAllByCompanyIdAndBiddingPackageCodeAndBplStateInAndStatus(
            Long companyId, String biddingPackageCode, List<String> states, int status);

    List<BiddingPackageLetter> findAllByCompanyIdAndBiddingPackageCodeAndBplStateNotInAndStatus(
            Long companyId, String biddingPackageCode, List<String> states, int status);


    @Query(value = "select bpl " +
            "from BiddingPackageLetter bpl " +
            "where bpl.companyId = :companyId " +
            "and bpl.biddingPackageCode = :biddingPackageCode " +
            "and bpl.status = 1 " +
            "and bpl.newCloseBiddingDate = " +
            "   (SELECT MAX(bpl.newCloseBiddingDate) FROM BiddingPackageLetter bpl where bpl.companyId = :companyId and bpl.biddingPackageCode = :biddingPackageCode)")
    Optional<BiddingPackageLetter> findByCompanyIdAndBiddingPackageCode(Long companyId, String biddingPackageCode);
    List<BiddingPackageLetter> findByBiddingPackageCodeIn(List<String> biddingPackageCode);
    Optional<BiddingPackageLetter> findByBiddingPackageCode(String biddingPackageCode);

    Optional<BiddingPackageLetter> findByCompanyIdAndStatusAndProcessInstanceId(Long cid, Integer status, Long pid);
}
