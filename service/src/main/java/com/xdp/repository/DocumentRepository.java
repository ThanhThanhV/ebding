package com.xdp.repository;

import com.xdp.lib.repo.BaseRepo;
import com.xdp.model.Document;
import org.apache.ibatis.annotations.Param;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.Date;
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
            "and doc.state <> 'Completed' " +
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
            String refType, String refId, String contentType, String contentId, String type,Integer status);
    List<Document> findByRefTypeAndRefIdAndSessionAndStateAndStatus(String refType, String refId, String session, String state, Integer status);
    List<Document> findBySessionAndStateAndStatus(String session, String state, Integer status);
    List<Document> findBySessionAndAgreeStateAndStatus(String session, String state, Integer status);

    List<Document> findByIdInAndSessionAndStateAndStatus(List<String> ids, String session, String state, Integer status);
    List<Document> findByIdInAndSessionAndAgreeStateAndStatus(List<String> ids, String session, String state, Integer status);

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

    @Query(value = "select doc from Document doc " +
            "where doc.biddingPackageCode = :biddingPackageCode " +
            "and doc.type in :docTypes " +
            "and doc.status = :status " +
            "and doc.createBy = :createBy " +
            "order by doc.createDate desc ")
    List<Document> findByBiddingPackageCodeAndStatusForPortalSubmited(String biddingPackageCode, String createBy, List<String> docTypes, Integer status);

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
            "and ( doc.createDate > :fromTime or coalesce(:fromTime, '2023-01-01 17:01:14.0000000')  = '2023-01-01 17:01:14.0000000') " +
            "order by doc.createDate asc ")
    List<Document> getAllByVendorSubmit(Long companyId, String refType, String refId, List<String> createBy,
                                        Integer status, Set<String> docTypeSubmitPortal, Date fromTime);

    @Query(value = "select doc from Document doc " +
            "where doc.companyId = :companyId " +
            "and doc.refType = :refType " +
            "and doc.refId = :refId " +
            "and doc.type = :type " +
            "and doc.status = :status " +
            "and (doc.locale = :locale or COALESCE(:locale, '#') = '#') " +
            "order by doc.createDate asc ")
    List<Document> findByRefTypeAndRefIdAndStatus2(Long companyId, String refType, String refId, String type,Integer status, String locale);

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

    @Query(value = """
    select d.id as dId, -- (id document)
    d.document_id,
    d."name",
    d.ref_id,
    d.ref_type ,
    d.state,
    a.file_id
    from ebidding_service_v2.document d
    inner join storage3_service.attachment a on a.ref_id = CAST(d.document_id AS varchar) and a.ref_type = 'document'
    where d.company_id = :companyId and d.state = 'Completed' and (
    	(d.ref_id in (:poIds)  and d.ref_type = 'purchase_order') or
    	(d.ref_id in (:bpIds) and d.ref_type = 'BiddingPackage') or
    	(d.ref_id in (:prIds) and d.ref_type = 'purchase_request') or
    	(d.ref_id in (:vspIds) and d.ref_type = 'VendorSelectionPlan') or
    	(d.ref_id in (:doIds) and d.ref_type = 'delivery_order') or 
    	(d.ref_id in (:cIds) and d.ref_type = 'SingleContract') or 
    	(d.ref_id in (:avspIds) and d.ref_type = 'DocumentAppraisalReport') or 
    	(d.ref_id in (:bdIds) and d.ref_type = 'BiddingDocument') or 
    	(d.ref_id in (:abdIds) and d.ref_type = 'AppraisalBiddingDocument') or 
    	(d.ref_id in (:efvIds) and d.ref_type = 'BiddingReport') or 
    	(d.ref_id in (:ncrIds) and d.ref_type = 'NegotiationContractReport') or 
    	(d.ref_id in (:brIds) and d.ref_type = 'BiddingReport') or 
    	(d.ref_id in (:darIds) and d.ref_type = 'DocumentAppraisalReport')
    )
    """, nativeQuery = true)
    List<Object[]> findByRefIds(Long companyId,
                                Set<String> poIds,
                                Set<String> bpIds,
                                Set<String> prIds,
                                Set<String> vspIds,
                                Set<String> doIds,
                                Set<String> cIds,
                                Set<String> avspIds,
                                Set<String> bdIds,
                                Set<String> abdIds,
                                Set<String> efvIds,
                                Set<String> ncrIds,
                                Set<String> brIds,
                                Set<String> darIds);

    @Query(value = """
    select d.id as dId, -- (id document)
    d.document_id,
    d."name",
    d.ref_id,
    d.ref_type ,
    d.state,
    a.file_id
    from ebidding_service_v2.document d
    inner join storage2_service.attachment a on a.ref_id = CAST(d.document_id AS varchar) and a.ref_type = 'document'
    where d.company_id = :companyId and d.state = 'Completed' and (
    	(d.ref_id in (:poIds)  and d.ref_type = 'purchase_order') or
    	(d.ref_id in (:bpIds) and d.ref_type = 'BiddingPackage') or
    	(d.ref_id in (:prIds) and d.ref_type = 'purchase_request') or
    	(d.ref_id in (:vspIds) and d.ref_type = 'VendorSelectionPlan') or
    	(d.ref_id in (:doIds) and d.ref_type = 'delivery_order') or 
    	(d.ref_id in (:cIds) and d.ref_type = 'SingleContract') or 
    	(d.ref_id in (:avspIds) and d.ref_type = 'DocumentAppraisalReport') or 
    	(d.ref_id in (:bdIds) and d.ref_type = 'BiddingDocument') or 
    	(d.ref_id in (:abdIds) and d.ref_type = 'AppraisalBiddingDocument') or 
    	(d.ref_id in (:efvIds) and d.ref_type = 'BiddingReport') or 
    	(d.ref_id in (:ncrIds) and d.ref_type = 'NegotiationContractReport') or 
    	(d.ref_id in (:brIds) and d.ref_type = 'BiddingReport') or 
    	(d.ref_id in (:darIds) and d.ref_type = 'DocumentAppraisalReport')
    )
    """, nativeQuery = true)
    List<Object[]> findByRefIdsDev(Long companyId,
                                Set<String> poIds,
                                Set<String> bpIds,
                                Set<String> prIds,
                                Set<String> vspIds,
                                Set<String> doIds,
                                Set<String> cIds,
                                Set<String> avspIds,
                                Set<String> bdIds,
                                Set<String> abdIds,
                                Set<String> efvIds,
                                Set<String> ncrIds,
                                Set<String> brIds,
                                Set<String> darIds);
}