package com.xdp.repository;

import com.xdp.lib.repo.BaseRepo;
import com.xdp.model.BiddingDocument;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.Set;


@Repository
public interface BiddingDocumentRepository extends JpaRepository<BiddingDocument, Long>, BaseRepo<BiddingDocument, Long> {
    List<BiddingDocument> findAllByBiddingIdAndStateInAndStatus(String biddingId, Set<String> state, Integer status);


    Optional<BiddingDocument> findByBiddingCodeAndStateInAndStatus(String biddingCode, Set<String> state, Integer status);

    boolean existsByCompanyIdAndBiddingCode(Long companyId, String biddingCode);

    Optional<BiddingDocument> findByBiddingCodeAndStatus(String biddingCode, Integer status);
    List<BiddingDocument> findByBiddingCodeIn(List<String> biddingCode);
    Optional<BiddingDocument> findByBiddingCode(String biddingCode);

    @Query(value = "SELECT bd " +
            "from BiddingDocument bd " +
            "where bd.status =:status and bd.state = :state and bd.biddingCode in (:biddingCodes)" )
    List<BiddingDocument> findByListBiddingCodeAndState(@Param("biddingCodes") List<String> biddingCodes,
                                                        @Param("status") Integer status,
                                                        @Param("state") String state);

    Optional<BiddingDocument> findByBiddingCodeAndStateNotIn(String biddingId, Set<String> state);

    Optional<BiddingDocument> findByBiddingCodeAndCompanyId(String biddingCode, Long companyId);


    Optional<BiddingDocument> findById(Long id);

    @Query(value = "SELECT bd " +
            "from BiddingDocument bd " +
            "where bd.type = :type " +
            "order by bd.createDate " +
            "DESC")
    List<BiddingDocument> findByType(String type);

    BiddingDocument findFirstByOrderByCreateDateDesc();

    BiddingDocument findFirstByCodeNotNullAndCodeStartingWithOrderByCreateDateDesc(String prefix);

    boolean existsByCode(String code);

    boolean findExistsByCode(String code);

    @Query(value = "SELECT DISTINCT d " +
            "from BiddingDocument d " +
            "left join Share s " +
            "on s.status = 1 and  ((d.id = cast(s.refId as long) and s.refType = 'BiddingDocument') or (d.biddingCode = s.refId and s.refType = 'BiddingPackage' and :follow = 1)) " +
            "where d.companyId = :companyId " +
            "and (((lower(d.code) like concat ('%', lower(:letter), '%') or COALESCE(:letter, '#') = '#')) " +
            "or ((lower(d.biddingCode) like concat ('%', lower(:letter), '%') or COALESCE(:letter, '#') = '#')) " +
            "or ((lower(d.biddingDocumentName) like concat ('%', lower(:letter), '%') or COALESCE(:letter, '#') = '#'))) " +
            "and ((d.createDate BETWEEN :start AND :end)) " +
            "and (d.biddingId IN :biddingIds OR COALESCE(:biddingIds, '#') = '#') " +
            "and (d.type = :typeDocument OR COALESCE(:typeDocument, '#') = '#') " +
            "and (d.createBy IN :users OR COALESCE(:users, '#') = '#') " +
            "and (d.state IN :state OR COALESCE(:state, '#') = '#') " +
            "and (d.biddingType IN :biddingType OR COALESCE(:biddingType, '#') = '#') " +
            "and (d.biddingMethod IN :biddingMethod OR COALESCE(:biddingMethod, '#') = '#') " +
            // Lĩnh vực mua sắm: hồ sơ của gói có ít nhất 1 dòng hàng thuộc lĩnh vực đã chọn
            "and (:sectorFilter = 0 or exists (select 1 from BiddingPackageItem bpi where bpi.companyId = d.companyId " +
            "     and bpi.biddingPackageCode = d.biddingCode and bpi.shoppingSectorId in :sectorIds)) " +
            "  and ((s.grantType = 'User' and s.grantId in (:userIds)) " +
            "       or (s.grantType = 'Group' and s.grantId in (:groups)) " +
            "       or (s.grantType = 'Org' and s.grantId like concat('/', :orgId, '/')) " +
            "      or d.createBy in (:userIds) or COALESCE(:full, 0) = 1)" +
            "or (:follow = 1 and :biddingCode is not null and d.biddingCode in (:biddingCode)) " +
            "order by d.createDate desc " +
            "")
    Page filterAndFind(Long companyId, String letter, Instant start, Instant end, Set<String> biddingIds,
                       String typeDocument, Set<String> users, Set<String> state,
                       Set<String> biddingType, Set<String> biddingMethod,
                       Integer sectorFilter, java.util.Collection<Long> sectorIds,
                       Integer full, List<String> userIds, List<String> groups, int follow, String orgId,
                       List<String> biddingCode,
                       Pageable pageable);

    Optional<BiddingDocument> findByIdAndStateIn(Long id, Set<String> state);

//    @Modifying
//    @Query(value = "UPDATE BiddingDocument d " +
//            "SET d.closedBiddingDate = :closedBiddingDate, d.openedBiddingDate = :openedBiddingDate " +
//            "where d.biddingCode = :biddingCode and d.bdState <> 'CANCELED_EOFFICE' ")
//    void updateOpenCloseBiddingDate(String biddingCode, Date closedBiddingDate, Date openedBiddingDate);

    Optional<BiddingDocument> findByCompanyIdAndStatusAndId(Long cid , Integer status , Long id);

    /** Hồ sơ của gói theo trạng thái — tìm hồ sơ chào giá đã duyệt có NCC chỉ định (PO chọn gói mua sắm trực tiếp). */
    List<BiddingDocument> findAllByCompanyIdAndBiddingCodeAndStateAndStatus(Long companyId, String biddingCode, String state, Integer status);

    @Query(value = "SELECT DISTINCT d " +
            "FROM BiddingDocument d " +
            "WHERE d.companyId = :companyId " +
            "AND ( " +
            "       (d.createBy IN (:userIds) OR COALESCE(:full, 0) = 1) " +
            "    OR (:follow = 1 AND :biddingCode IS NOT NULL AND d.biddingCode IN (:biddingCode)) " +
            "    )")
    Page<BiddingDocument> findByCompanyIdOrBiddingCode(@Param("companyId") Long companyId,
                                                       @Param("userIds") List<String> userIds,
                                                       @Param("biddingCode") List<String> biddingCode,
                                                       @Param("full") Integer full,
                                                       @Param("follow") int follow,
                                                       Pageable pageable);

    @Query(value = "SELECT DISTINCT d " +
            "FROM BiddingDocument d " +
            "WHERE d.companyId = :companyId " +
            "AND d.biddingId IN (:allowedBiddingIds) " +
            "AND ( " +
            "       (d.createBy IN (:userIds) OR COALESCE(:full, 0) = 1) " +
            "    OR (:follow = 1 AND :biddingCode IS NOT NULL AND d.biddingCode IN (:biddingCode)) " +
            "    )")
    Page<BiddingDocument> findByCompanyIdOrBiddingCodeAndBiddingIdIn(@Param("companyId") Long companyId,
                                                       @Param("userIds") List<String> userIds,
                                                       @Param("biddingCode") List<String> biddingCode,
                                                       @Param("full") Integer full,
                                                       @Param("follow") int follow,
                                                       @Param("allowedBiddingIds") List<String> allowedBiddingIds,
                                                       Pageable pageable);

    Page<BiddingDocument> findByCompanyId(Long cid, Pageable pageable);
    List<BiddingDocument> findByCompanyId(Long cid);

    List<BiddingDocument> findAllByBiddingCodeIn(List<String> biddingCodes);

    @Query("SELECT bd FROM BiddingDocument bd WHERE " +
            "(bd.companyId = :companyId) AND " +
            "(:#{#currentDate == null} = true OR bd.documentReleaseDate <= :currentDate)")
    List<BiddingDocument> findByDocumentReleaseDateLte( @Param("companyId") Long companyId,
                                                        @Param("currentDate") Instant currentDate);

    @Query("SELECT bd FROM BiddingDocument bd WHERE " +
            "(bd.companyId = :companyId) AND " +
            "(:#{#currentDate == null} = true OR bd.documentReleaseDate <= :currentDate) AND " +
            "(:#{#currentDate2 == null} = true OR bd.documentReleaseDate >= :currentDate2)")
    List<BiddingDocument> findByDocumentReleaseDateLteAndBidClosingTimeAfter(@Param("companyId") Long companyId,
                                                                             @Param("currentDate") Instant currentDate,
                                                                             @Param("currentDate2") Instant currentDate2);

    @Query("SELECT bd FROM BiddingDocument bd WHERE " +
            "(bd.companyId = :companyId) AND " +
            "(:#{#currentDate == null} = true OR bd.documentReleaseDate <= :currentDate) AND " +
            "(:#{#currentDate2 == null} = true OR bd.documentReleaseDate <= :currentDate2)")
    List<BiddingDocument> findByDocumentReleaseDateLteAndBidClosingTimeBefore(@Param("companyId") Long companyId,
                                                                              @Param("currentDate") Instant currentDate,
                                                                              @Param("currentDate2") Instant currentDate2);
}