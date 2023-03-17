package com.xdp.repository;

import com.xdp.lib.repo.BaseRepo;
import com.xdp.model.Document;
import com.xdp.model.PurchaseRequisition;
import org.camunda.feel.syntaxtree.In;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Date;
import java.util.List;
import java.util.Optional;


@Repository
public interface DocumentRepository extends JpaRepository<Document, String>, BaseRepo<Document, String> {
    @Query(value = "select doc from Document doc " +
            "where doc.refType = :refType " +
            "and doc.refId = :refId " +
            "and (doc.createBy = :createBy or COALESCE(:createBy, '#') = '#') " +
            "and doc.status = :status " +
            "and ( " +
            " (doc.type not in ('DOC_TYPE_ATTEND_BIDDING_DOCUMENTARY','DOC_TYPE_TECHNICAL_ATTEND_BIDDING_DOCUMENTARY','DOC_TYPE_FINANCIAL_ATTEND_BIDDING_DOCUMENTARY')) " +
            " or (doc.type in ('DOC_TYPE_ATTEND_BIDDING_DOCUMENTARY','DOC_TYPE_TECHNICAL_ATTEND_BIDDING_DOCUMENTARY','DOC_TYPE_FINANCIAL_ATTEND_BIDDING_DOCUMENTARY') " +
            "     and doc.state = 'Attended') " +
            ") " +
            "and doc.ref is null " +
            "order by doc.createDate asc ")
    Page<Document> findByRefTypeAndRefIdAndStatus(String refType, String refId, String createBy, Integer status, Pageable pageable);
    @Query(value = "select doc from Document doc " +
            "where doc.refType = :refType " +
            "and doc.refId = :refId " +
            "and doc.status = :status " +
            "and doc.ref is not null " +
            "order by doc.createDate asc ")
    Page<Document> findSignedByRefTypeAndRefIdAndStatus(String refType, String refId, Integer status, Pageable pageable);
    List<Document> findByRefTypeAndRefIdAndContentType(String refType, String refId, String contentType);
    List<Document> findByRefTypeAndRefIdAndIdIn(String refType, String refId, List<String> ids);
    Optional<Document> findByRefTypeAndRefIdAndContentTypeAndContentIdAndTypeAndStatus(
            String refType, String refId, String contentType, String contentId, String type,Integer status);
    List<Document> findByRefTypeAndRefIdAndSessionAndStateAndStatus(String refType, String refId, String session, String state, Integer status);
    List<Document> findBySessionAndStateAndStatus(String session, String state, Integer status);

    @Query(value = "select doc from Document doc " +
            "where doc.biddingPackageCode = :biddingPackageCode " +
            "and doc.status = :status " +
            "and doc.ref is null " +
            "order by doc.createDate asc ")
    Page<Document> findByBiddingPackageCodeAndStatus(String biddingPackageCode, Integer status, Pageable pageable);

    @Query(value = "select doc from Document doc " +
            "where ((doc.biddingPackageCode = :biddingPackageCode) " +
            "           or (doc.refType = 'EstimateAppraisal' and doc.refId in :ids)) " +
            "and doc.status = :status " +
            "and doc.ref is null " +
            "order by doc.createDate asc ")
    Page<Document> findByBiddingPackageCodeAndEstimatedAndStatus(String biddingPackageCode, List<String> ids, Integer status, Pageable pageable);

    @Query(value = "select doc from Document doc " +
            "where doc.biddingPackageCode = :biddingPackageCode " +
            "and doc.status = :status " +
            "and doc.ref is not null " +
            "order by doc.createDate asc ")
    Page<Document> findSignedByBiddingPackageCodeAndStatus(String biddingPackageCode, Integer status, Pageable pageable);

    @Query(value = "select doc from Document doc " +
            "where ((doc.biddingPackageCode = :biddingPackageCode) " +
            "           or (doc.refType = 'EstimateAppraisal' and doc.refId in :ids)) " +
            "and doc.status = :status " +
            "and doc.ref is not null " +
            "order by doc.createDate asc ")
    Page<Document> findSignedByBiddingPackageCodeAndEstimatedAndStatus(String biddingPackageCode, List<String> ids, Integer status, Pageable pageable);

    @Query(value = "select doc from Document doc " +
            "where doc.biddingPackageCode = :biddingPackageCode " +
            "and doc.refType in :refTypes " +
            "and doc.status = :status " +
            "and doc.ref is not null " +
            "order by doc.createDate asc ")
    List<Document> findByBiddingPackageCodeAndStatusForPortal(String biddingPackageCode, List<String> refTypes, Integer status);

    @Query(value = "select doc from Document doc " +
            "where doc.biddingPackageCode = :biddingPackageCode " +
            "and doc.refType in :refTypes " +
            "and doc.status = :status " +
            "and doc.ref is not null " +
            "order by doc.createDate asc ")
    Page<Document> findByBiddingPackageCodeAndStatusForPortal(String biddingPackageCode, List<String> refTypes, Integer status, Pageable pageable);

    @Query(value = "select doc from Document doc " +
            "where doc.biddingPackageCode = :biddingPackageCode " +
//            "and doc.refType in ('BiddingPackageLetter', 'BiddingDocument') " +
            "and ((doc.refType = 'BiddingDocument') or (doc.refType = :refType and doc.refId = :refId)) " +
            "and doc.status = :status " +
            "and doc.ref is not null " +
            "order by doc.createDate asc ")
    Page<Document> findByBiddingPackageCodeAndStatusForPortal2(String biddingPackageCode, String refType, String refId, Integer status, Pageable pageable);

    @Query(value = "select doc from Document doc " +
            "where doc.biddingPackageCode = :biddingPackageCode " +
            "and doc.type in :docTypes " +
            "and doc.status = :status " +
            "and doc.createBy = :createBy " +
            "order by doc.createDate desc ")
    List<Document> findByBiddingPackageCodeAndStatusForPortalSubmited(String biddingPackageCode, String createBy, List<String> docTypes, Integer status);
}