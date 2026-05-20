package com.xdp.repository;

import com.xdp.dto.PortalTenderNoticeDtoInterface;
import com.xdp.lib.repo.BaseRepo;
import com.xdp.model.TenderNotice;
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
public interface TenderNoticeRepository extends JpaRepository<TenderNotice, String>, BaseRepo<TenderNotice, String> {
    @Query(value = "SELECT bd " +
            "from TenderNotice bd " +
            "where bd.type = :type " +
            "order by bd.createDate " +
            "DESC")
    List<TenderNotice> findByTypeValue(String type);

    Optional<TenderNotice> findByIdAndStatusIn(String id, Set<Integer> status);

    Optional<TenderNotice> findByBiddingCodeAndTypeAndStatusIn(String biddingCode, String type, Set<Integer> status);

    @Query(value = "SELECT DISTINCT d " +
            "from TenderNotice d " +
            "left join Share s " +
            "on s.status = 1 and  ((d.id = s.refId and s.refType = 'TenderNotice') or (d.biddingCode = s.refId and s.refType = 'BiddingPackage' and :follow = 1)) " +
            "where ((lower(d.noticeTitle) like concat ('%', lower(:noticeTitle), '%') or COALESCE(:noticeTitle, '#') = '#') " +
            "or (lower(d.code) like concat ('%', lower(:noticeTitle), '%') or COALESCE(:noticeTitle, '#') = '#') " +
            "or (lower(d.biddingCode) like concat ('%', lower(:noticeTitle), '%') or COALESCE(:noticeTitle, '#') = '#') " +
            "or (lower(d.biddingName) like concat ('%', lower(:noticeTitle), '%') or COALESCE(:noticeTitle, '#') = '#'))" +
            "and (d.createDate BETWEEN :start AND :end) " +
            "and (d.postDate BETWEEN :startPost AND :endPost) " +
            "and (d.biddingCode IN :biddingCode OR COALESCE(:biddingCode, '#') = '#') " +
            "and (d.status IN :status OR COALESCE(:status, 9) = 9) " +
            "  and ((s.grantType = 'User' and s.grantId in (:userIds)) " +
            "      or (s.grantType = 'Group' and s.grantId in (:groups)) " +
            "      or (s.grantType = 'Org' and s.grantId like concat('/', :orgId, '/')) " +
            "      or d.createBy in (:userIds) or COALESCE(:full, 0) = 1) " +
            "or (:follow = 1 and :biddingPackageCode is not null and d.biddingCode in (:biddingPackageCode))" +
            "order by d.createDate desc " +
            "")
    Page filterAndFind(String noticeTitle, Instant start, Instant end,
                       Instant startPost, Instant endPost,
                       Set<String> biddingCode, Set<Integer> status,
                       Integer full, List<String> userIds, List<String> groups, int follow, String orgId,
                       List<String> biddingPackageCode,
                       Pageable pageable);

    @Query(value = "SELECT d " +
            "from TenderNotice d " +
            "where ((lower(d.noticeTitle) like concat ('%', lower(:noticeTitle), '%') or COALESCE(:noticeTitle, '#') = '#') " +
            "or (lower(d.code) like concat ('%', lower(:noticeTitle), '%') or COALESCE(:noticeTitle, '#') = '#') " +
            "or (lower(d.biddingName) like concat ('%', lower(:noticeTitle), '%') or COALESCE(:noticeTitle, '#') = '#'))" +
            "and (d.createDate BETWEEN :start AND :end) " +
            "and (d.type = :type OR COALESCE(:type, '#') = '#')" +
            "and (d.selectVendorType IN :selectVendorType) " +
            "and (d.postDate BETWEEN :startPost AND :endPost) " +
            "and (d.biddingCode IN :biddingCode OR COALESCE(:biddingCode, '#') = '#') " +
            "and (d.status IN :status OR COALESCE(:status, 9) = 9) " +
            "order by d.createDate desc " +
            "")
    Page filterAndFindLanguage(String noticeTitle, Instant start, Instant end, String type,
                       Instant startPost, Instant endPost, Set<String> selectVendorType,
                       Set<String> biddingCode, Set<Integer> status, Pageable pageable);

    @Query(value = "SELECT DISTINCT d " +
            "from TenderNotice d " +
            "left join Share s " +
            "on s.status = 1 and  ((d.id = s.refId and s.refType = 'TenderNotice') or (d.biddingCode = s.refId and s.refType = 'BiddingPackage' and :follow = 1)) " +
            "where ((lower(d.noticeTitle) like concat ('%', lower(:letter), '%') or COALESCE(:letter, '#') = '#') " +
                "or (lower(d.code) like concat ('%', lower(:letter), '%') or COALESCE(:letter, '#') = '#') " +
                "or (lower(d.biddingCode) like concat ('%', lower(:letter), '%') or COALESCE(:letter, '#') = '#') " +
                "or (lower(d.biddingName) like concat ('%', lower(:letter), '%') or COALESCE(:letter, '#') = '#')) " +
            "and (d.createDate BETWEEN :start AND :end) " +
            "and (d.biddingCode IN :biddingCode OR COALESCE(:biddingCode, '#') = '#') " +
//            "and (d.status IN :status OR COALESCE(:status, 9) = 9) " +
            "  and ((s.grantType = 'User' and s.grantId in (:userIds)) " +
            "      or (s.grantType = 'Group' and s.grantId in (:groups)) " +
            "      or (s.grantType = 'Org' and s.grantId like concat('/', :orgId, '/')) " +
            "      or d.createBy in (:userIds) or COALESCE(:full, 0) = 1) " +
            "or (:follow = 1 and :biddingPackageCode is not null and d.biddingCode in (:biddingPackageCode))" +
            "order by d.createDate desc " +
            "")
    Page filterAndFindWithoutPostDate(String letter, Instant start, Instant end,
                                      Set<String> biddingCode,
//                                      Set<Integer> status,
                                      Integer full,
                                      List<String> userIds,
                                      List<String> groups, int follow, String orgId,
                                        List<String> biddingPackageCode,
                                      Pageable pageable);

    @Query(value = "SELECT d " +
            "from TenderNotice d " +
            "where ((lower(d.noticeTitle) like concat ('%', lower(:letter), '%') or COALESCE(:letter, '#') = '#') " +
                "or (lower(d.code) like concat ('%', lower(:letter), '%') or COALESCE(:letter, '#') = '#') " +
                "or (lower(d.biddingName) like concat ('%', lower(:letter), '%') or COALESCE(:letter, '#') = '#')) " +
            "and (d.createDate BETWEEN :start AND :end) " +
            "and (d.type = :type OR COALESCE(:type, '#') = '#')" +
            "and (d.selectVendorType IN :selectVendorType) " +
            "and (d.biddingCode IN :biddingCode OR COALESCE(:biddingCode, '#') = '#') " +
            "and (:status IS NULL OR d.status IN :status) " +
            "order by d.createDate desc " +
            "")
Page filterAndFindWithoutPostDateLanguage(String letter, Instant start, Instant end,
                                      Set<String> selectVendorType, String type,
                                      Set<String> biddingCode,
                                          List<Integer> status,
                                      Pageable pageable);

    // @@@FIXME: cần sửa lại cho trường hợp gói thầu ko có thông báo, dành cho chỉ định nhà thầu
    /*
    @Query(value = "SELECT tn.biddingCode as biddingCode, tn.biddingName as biddingName, tn.id as id, tn.code as code, " +
            "tn.name as name, tn.typeContract as typeContract, bpv.state as state, " +
            "tn.releasePrepareBiddingDocumentDate as releasePrepareBiddingDocumentDate, " +
            "tn.releaseBiddingDocumentDate as releaseBiddingDocumentDate, tn.closeBiddingDate as closeBiddingDate, " +
            "tn.openBiddingDate as openBiddingDate, bpv.userId as userId, tn.status as tenderStatus " +
            "from TenderNotice tn " +
            "inner join BiddingPackageVendor bpv " +
            "on tn.biddingCode = bpv.biddingPackageCode " +
            "where bpv.userId = :uid " +
            "and tn.status <> 0 " +
            "and bpv.status <> 0 " +
            "and ((lower(tn.biddingName) like concat ('%', lower(:query), '%') or COALESCE(:query, '#') = '#') " +
            "   or (lower(tn.biddingCode) like concat ('%', lower(:query), '%') or COALESCE(:query, '#') = '#'))" +
            "and (bpv.state in (:state) or COALESCE(:state, '#') = '#') " +
            "order by tn.createDate desc")
    Page<PortalTenderNoticeDtoInterface> getBiddingPackageByUser(String uid, @Param("query") String query,
                                                                 @Param("state") List<String> state, Pageable pageable);
    */
    @Query(value = "SELECT bp.code as biddingCode, bp.name as biddingName, bp.id as id, " +
            "bp.contractType as typeContract, bpv.state as state, bpv.userId as userId, " +
            "bp.biddingDocumentPublish as releaseBiddingDocumentDate, " +
            "bp.newCloseTime as newCloseBiddingDate, " +
            "bp.closeTime as closeBiddingDate " +
            "from BiddingPackage bp " +
            "inner join BiddingPackageVendor bpv " +
            "on bp.code = bpv.biddingPackageCode " +
            "where bpv.userId = :uid " +
            "and bp.status <> 0 " +
            "and bpv.status <> 0 " +
            "and bpv.state <> 'REJECTED' " +
            "and ((lower(bp.name) like concat ('%', lower(:query), '%') or COALESCE(:query, '#') = '#') " +
            "   or (lower(bp.code) like concat ('%', lower(:query), '%') or COALESCE(:query, '#') = '#'))" +
            "and (bpv.biddingPackageCode in (:codes) or COALESCE(:codes, '#') = '#') " +
            "order by bp.createDate desc")
    Page<PortalTenderNoticeDtoInterface> getBiddingPackageByUser(@Param("uid") String uid,
                                                                 @Param("query") String query,
                                                                 @Param("codes") List<String> codes,
                                                                 Pageable pageable);

    @Query(value = "SELECT bp.code as biddingCode, bp.name as biddingName, bp.id as id, " +
            "bp.contractType as typeContract, bpv.state as state, bpv.userId as userId, " +
            "bp.biddingDocumentPublish as releaseBiddingDocumentDate, " +
            "bp.newCloseTime as newCloseBiddingDate, " +
            "bp.closeTime as closeBiddingDate " +
            "from BiddingPackage bp " +
            "inner join BiddingPackageVendor bpv " +
            "on bp.code = bpv.biddingPackageCode " +
            "where bpv.code = :code " +
            "and bp.status <> 0 " +
            "and bpv.status <> 0 " +
            "and bpv.state <> 'REJECTED' " +
            "and ((lower(bp.name) like concat ('%', lower(:query), '%') or COALESCE(:query, '#') = '#') " +
            "   or (lower(bp.code) like concat ('%', lower(:query), '%') or COALESCE(:query, '#') = '#'))" +
            "and (bpv.biddingPackageCode in (:codes) or COALESCE(:codes, '#') = '#') " +
            "order by bp.createDate desc")
    Page<PortalTenderNoticeDtoInterface> getBiddingPackageByVendorCode(@Param("code") String code,
                                                                 @Param("query") String query,
                                                                 @Param("codes") List<String> codes,
                                                                 Pageable pageable);

    List<TenderNotice> findByCompanyIdAndBiddingCode(Long companyId, String biddingPackageCode);

    List<TenderNotice> findAllByBiddingCodeIn(List<String> biddingCode);
}