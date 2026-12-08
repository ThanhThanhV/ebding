package com.xdp.repository;

import com.xdp.lib.repo.BaseRepo;
import com.xdp.model.Document;
import org.springframework.data.repository.query.Param;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.Set;


@Repository
public interface DocumentRepository extends JpaRepository<Document, String>, BaseRepo<Document, String> {
    @Query(value = "select doc from Document doc " +
            "where doc.refType = :refType " +
            "and doc.refId = :refId " +
            "and (doc.createBy = :createBy or COALESCE(:createBy, '#') = '#') " +
            "and doc.status = :status " +
//            "and (doc.type in :docTypeSubmitPortal) " +
            "and doc.state not in ('Completed', 'Published', 'Recalled') " +
            "order by doc.createDate asc ")
    Page<Document> findByRefTypeAndRefIdAndStatus(String refType, String refId, String createBy, Integer status, Pageable pageable);

    @Query(value = "select doc from Document doc " +
            "where doc.refType = :refType " +
            "and doc.refId = :refId " +
            "and (doc.createBy = :createBy or COALESCE(:createBy, '#') = '#') " +
            "and doc.status in :status " +
            "and (doc.type is null or doc.type not in :docTypeSubmitPortal or (doc.type in :docTypeSubmitPortal and doc.state = 'Attended')) " +
            "and doc.state <> 'Completed' " +
            "order by doc.createDate asc ")
    Page<Document> findByRefTypeAndRefIdAndStatusAll(String refType, String refId, String createBy, Set<Integer> status, Set<String> docTypeSubmitPortal, Pageable pageable);

    @Query(value = "select doc from Document doc " +
            "where doc.refType = :refType " +
            "and doc.refId = :refId " +
            "and doc.status = :status " +
            "and (doc.contentType = :contentType or COALESCE(:contentType, '#') = '#') " +
            "and (doc.contentId = :contentId or COALESCE(:contentId, '#') = '#') " +
            "and doc.state = 'Completed' " +
            "order by doc.createDate asc ")
    Page<Document> findSignedByRefTypeAndRefIdAndStatus(String refType, String refId, String contentType, String contentId, Integer status, Pageable pageable);

    List<Document> findByRefTypeAndRefIdAndContentType(String refType, String refId, String contentType);

    List<Document> findByRefTypeAndRefIdAndIdIn(String refType, String refId, List<String> ids);

    Optional<Document> findByRefTypeAndRefIdAndContentTypeAndContentIdAndTypeAndStatus(
            String refType, String refId, String contentType, String contentId, String type, Integer status);

    List<Document> findByRefTypeAndRefIdAndSessionAndStateAndStatus(String refType, String refId, String session, String state, Integer status);

    List<Document> findBySessionAndStateAndStatus(String session, String state, Integer status);

    List<Document> findBySessionAndAgreeStateAndStatus(String session, String state, Integer status);

    List<Document> findByIdInAndSessionAndStateAndStatus(List<String> ids, String session, String state, Integer status);

    List<Document> findByIdInAndSessionAndAgreeStateAndStatus(List<String> ids, String session, String state, Integer status);

    @Query("select d from Document d " +
            "where d.refType in :refTypes " +
            "and d.refId in :refIds " +
            "and d.state in :state " +
            "order by d.createDate asc")
    Page<Document> findByRefTypeInAndRefIdInAndState(
            List<String> refTypes,
            List<String> refIds,
            List<String> state,
            Pageable pageable);

    @Query(value = "select doc from Document doc " +
            "where doc.biddingPackageCode = :biddingPackageCode " +
            "and doc.status = :status " +
            "and doc.refType <> 'BiddingPackagePortal' " +
            "and doc.state <> 'Completed' " +
            "order by doc.createDate asc ")
    Page<Document> findByBiddingPackageCodeAndStatus(String biddingPackageCode, Integer status, Pageable pageable);

    @Query(value = "select doc from Document doc " +
            "where ((doc.biddingPackageCode = :biddingPackageCode) " +
            "           or (doc.refType = 'EstimateAppraisal' and doc.refId in :ids)) " +
            "and doc.status = :status " +
            "and doc.refType <> 'BiddingPackagePortal' " +
            "and doc.state <> 'Completed' " +
            "order by doc.createDate asc ")
    Page<Document> findByBiddingPackageCodeAndEstimatedAndStatus(String biddingPackageCode, List<String> ids, Integer status, Pageable pageable);

    @Query(value = "select doc from Document doc " +
            "where doc.biddingPackageCode = :biddingPackageCode " +
            "and doc.status = :status " +
            "and (doc.contentType = :contentType or COALESCE(:contentType, '#') = '#') " +
            "and (doc.contentId = :contentId or COALESCE(:contentId, '#') = '#') " +
            "and doc.state = 'Completed' " +
            "order by doc.createDate asc ")
    Page<Document> findSignedByBiddingPackageCodeAndStatus(String biddingPackageCode, String contentType, String contentId, Integer status, Pageable pageable);

    @Query(value = "select doc from Document doc " +
            "where ((doc.biddingPackageCode = :biddingPackageCode) " +
            "           or (doc.refType = 'EstimateAppraisal' and doc.refId in :ids)) " +
            "and doc.status = :status " +
            "and (doc.contentType = :contentType or COALESCE(:contentType, '#') = '#') " +
            "and (doc.contentId = :contentId or COALESCE(:contentId, '#') = '#') " +
            "and doc.state = 'Completed' " +
            "order by doc.createDate asc ")
    Page<Document> findSignedByBiddingPackageCodeAndEstimatedAndStatus(String biddingPackageCode, List<String> ids, String contentType, String contentId, Integer status, Pageable pageable);

    @Query(value = "select doc from Document doc " +
            "where doc.biddingPackageCode = :biddingPackageCode " +
            "and ((doc.refType in :refTypes and doc.ref is not null) or doc.isPublic = 1) " +
            "and doc.status = :status " +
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
            "and (doc.contentType = :contentType or COALESCE(:contentType, '#') = '#') " +
            "and (doc.contentId = :contentId or COALESCE(:contentId, '#') = '#') " +
            "and doc.state = 'Completed' " +
            "order by doc.createDate asc ")
    Page<Document> findByBiddingPackageCodeAndStatusForPortal2(String biddingPackageCode, String refType, String refId, String contentType, String contentId, Integer status, Pageable pageable);

    @Query(value = """
                select * from ebidding_service_v2.document
                where status <> 0
                  and bidding_package_code = :biddingPackageCode
                  and (:docTypes is null or type = any(:docTypes))
                  and status = :status
                  and create_by = coalesce(:createBy, :vendorCode)
                order by create_date desc
            """, nativeQuery = true)
    List<Document> findByBiddingPackageCodeAndStatusForPortalSubmited(
            @Param("biddingPackageCode") String biddingPackageCode,
            @Param("createBy") String createBy,
            @Param("vendorCode") String vendorCode,
            @Param("docTypes") String[] docTypes,
            @Param("status") Integer status
    );


    @Query(value = "select doc from Document doc " +
            "where doc.biddingPackageCode = :biddingPackageCode " +
            "and doc.type in :docTypes " +
            "and doc.status = :status " +
            "order by doc.createDate desc " +
            "limit 1"
    )
    List<Document> findForBiddingEvaluation(@Param("biddingPackageCode") String biddingPackageCode, @Param("docTypes") List<String> docTypes, @Param("status") Integer status);


    boolean existsByCompanyIdAndRefTypeAndRefIdAndNameAndStatus(Long companyId, String refType, String refId,
                                                                String name, int status);

    boolean existsByCompanyIdAndRefTypeAndRefIdAndCreateByAndNameAndStatusIn(
            Long companyId, String refType, String refId, String createBy, String name, List<Integer> status);

    @Query(value = "select doc from Document doc " +
            "where (doc.biddingPackageCode = :biddingPackageCode or COALESCE(:biddingPackageCode, '#') = '#') " +
            "and doc.status = :status " +
            "and (doc.refId = :refId or COALESCE(:refId, '#') = '#') " +
            "and (doc.refType = :refType or COALESCE(:refType, '#') = '#') " +
            "order by doc.createDate asc ")
    List<Document> findSignedByRefTypeAndRefIdAndStatus(String biddingPackageCode, String refType, String refId, Integer status);

    @Query(value = "select doc from Document doc " +
            "where doc.companyId = :companyId " +
            "and (doc.biddingPackageCode = :biddingPackageCode or COALESCE(:biddingPackageCode, '#') = '#') " +
            "and (doc.refId = :refId or COALESCE(:refId, '#') = '#') " +
            "and (doc.refType = :refType or COALESCE(:refType, '#') = '#') " +
            "and (doc.contentType = :contentType or COALESCE(:contentType, '#') = '#') " +
            "and (doc.type = :type or COALESCE(:type, '#') = '#') " +
            "and (doc.state = :state or COALESCE(:state, '#') = '#') " +
            "order by doc.createDate asc ")
    Page<Document> fitler(Long companyId, String biddingPackageCode, String refId, String refType, String contentType,
                          String type, String state, Pageable pageable);

    @Query(value = "select doc from Document doc " +
            "where doc.companyId = :companyId " +
            "and doc.refType = :refType " +
            "and doc.refId = :refId " +
            "and (doc.createBy in (:createBy) or COALESCE(:createBy, '#') = '#') " +
            "and doc.status = :status " +
            "and doc.type in :docTypeSubmitPortal " +
            "and (cast(:fromTime as timestamp) is null or doc.createDate > :fromTime) " +
            "order by doc.createDate asc ")
    List<Document> getAllByVendorSubmit(Long companyId, String refType, String refId, List<String> createBy,
                                        Integer status, Set<String> docTypeSubmitPortal, Instant fromTime);

    @Query(value = "select doc from Document doc " +
            "where doc.companyId = :companyId " +
            "and doc.refType = :refType " +
            "and doc.refId = :refId " +
            "and doc.type = :type " +
            "and doc.status = :status " +
            "and (doc.locale = :locale or COALESCE(:locale, '#') = '#') " +
            "order by doc.createDate asc ")
    List<Document> findByRefTypeAndRefIdAndStatus2(Long companyId, String refType, String refId, String type, Integer status, String locale);

    /**
     * Toàn bộ tài liệu gắn TRỰC TIẾP vào một bản ghi, không lọc theo state của file.
     * Dùng cho "Tài liệu tham chiếu" (ORG-TASK-001678) — file đã upload thì hiện, bất kể bản ghi cha đang ở bước nào.
     */
    @Query(value = "select doc from Document doc " +
            "where doc.companyId = :companyId " +
            "and doc.refType = :refType " +
            "and doc.refId = :refId " +
            "and doc.status = :status " +
            "order by doc.createDate asc ")
    List<Document> findAllByRef(@Param("companyId") Long companyId,
                                @Param("refType") String refType,
                                @Param("refId") String refId,
                                @Param("status") Integer status);

    @Query(value = "select doc.ref as ref " +
            "from Document doc " +
            "where doc.companyId = :companyId " +
            "and doc.biddingPackageCode = :biddingPackageCode " +
            "and doc.name = 'F005_6 CV gui cac Cong ty gia han.pdf'" +
            "and doc.type = 'DOC_TYPE_DOCUMENTARY'" +
            "and doc.modifiedDate = " +
            "  (SELECT MAX(doc.modifiedDate) FROM Document doc where doc.companyId = :companyId and doc.biddingPackageCode = :biddingPackageCode)")
    List<String> findByCompanyIdAndBiddingPackageCode(@Param("companyId") Long companyId,
                                                      @Param("biddingPackageCode") String biddingPackageCode);

}