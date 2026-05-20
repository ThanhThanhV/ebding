package com.xdp.repository;

import com.xdp.lib.repo.BaseRepo;
import com.xdp.model.ClarifyBiddingDocument;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.Set;


@Repository
public interface ClarifyBiddingDocumentRepository extends JpaRepository<ClarifyBiddingDocument, Long>, BaseRepo<ClarifyBiddingDocument, Long> {
    @Query(value = "SELECT d " +
            "from ClarifyBiddingDocument d " +
            "where ((lower(d.requiredLocationDocument) like concat ('%', lower(:letter), '%') or COALESCE(:letter, '#') = '#') " +
            "   OR (lower(d.question) like concat ('%', lower(:letter), '%') or COALESCE(:letter, '#') = '#') " +
            "   OR (lower(d.answer) like concat ('%', lower(:letter), '%') or COALESCE(:letter, '#') = '#') " +
            "   OR (lower(d.note) like concat ('%', lower(:letter), '%') or COALESCE(:letter, '#') = '#') " +
            "   OR (lower(d.contentEvaluate) like concat ('%', lower(:letter), '%') or COALESCE(:letter, '#') = '#') " +
            "   OR (lower(d.contentProfile) like concat ('%', lower(:letter), '%') or COALESCE(:letter, '#') = '#')) " +
            "and (d.state IN :state OR COALESCE(:state, '#') = '#') " +
            "and d.biddingCode = :biddingCode " +
            "and d.type = :type " +
            "and d.vendorId = :vendorId " +
            "order by d.createDate desc " +
            "")
    Page findByBiddingCodeAndTypeAndVendorIdHSMT(String letter, List<String> state, String biddingCode,
                                             String type, String vendorId, Pageable pageable);

    @Query(value = "SELECT d " +
            "from ClarifyBiddingDocument d " +
            "where ((lower(d.requiredLocationDocument) like concat ('%', lower(:letter), '%') or COALESCE(:letter, '#') = '#') " +
            "   OR (lower(d.question) like concat ('%', lower(:letter), '%') or COALESCE(:letter, '#') = '#') " +
            "   OR (lower(d.answer) like concat ('%', lower(:letter), '%') or COALESCE(:letter, '#') = '#') " +
            "   OR (lower(d.note) like concat ('%', lower(:letter), '%') or COALESCE(:letter, '#') = '#') " +
            "   OR (lower(d.contentEvaluate) like concat ('%', lower(:letter), '%') or COALESCE(:letter, '#') = '#') " +
            "   OR (lower(d.contentProfile) like concat ('%', lower(:letter), '%') or COALESCE(:letter, '#') = '#')) " +
            "and (d.state IN :state OR COALESCE(:state, '#') = '#') " +
            "and d.state IN :stateIn " +
            "and d.biddingCode = :biddingCode " +
            "and d.type = :type " +
            "and d.vendorId = :vendorId " +
            "order by d.createDate desc " +
            "")
    Page findByBiddingCodeAndTypeAndVendorIdHSDT(String letter, List<String> state, List<String> stateIn, String biddingCode,
                                             String type, String vendorId, Pageable pageable);

    @Query(value = "SELECT d " +
            "from ClarifyBiddingDocument d " +
            "where ((lower(d.requiredLocationDocument) like concat ('%', lower(:letter), '%') or COALESCE(:letter, '#') = '#') " +
            "   OR (lower(d.question) like concat ('%', lower(:letter), '%') or COALESCE(:letter, '#') = '#') " +
            "   OR (lower(d.answer) like concat ('%', lower(:letter), '%') or COALESCE(:letter, '#') = '#') " +
            "   OR (lower(d.note) like concat ('%', lower(:letter), '%') or COALESCE(:letter, '#') = '#')) " +
            "and d.biddingCode = :biddingCode " +
            "and d.type = :type " +
            "and (d.state IN :state OR COALESCE(:state, '#') = '#') " +
            "and (d.vendorId IN :vendorId OR COALESCE(:vendorId, '#') = '#') " +
            "and (lower(d.tag) like concat ('%', lower(:tag), '%') or COALESCE(:tag, '#') = '#') " +
            "and (d.sameQuestion IN :sameQuestion OR COALESCE(:sameQuestion, '#') = '#') " +
            "order by d.createDate desc " +
            "")
    Page findByBiddingCodeAndTypeAndStateCheckNull(String letter, String biddingCode, String type,
                                                   Set<String> state, Set<String> vendorId, List<String> tag, Set<String> sameQuestion,
                                                   Pageable pageable);

    Optional<ClarifyBiddingDocument> findByIdAndTypeAndStateIn(Long id, String type, Set<String> state);

    List<ClarifyBiddingDocument> findByIdInAndTypeInAndStateIn(Set<Long> id, Set<String> type, Set<String> state);

//    Optional<ClarifyBiddingDocument> findByIdAndTypeAndStateIn(String id, String type, Set<String> state);

    List<ClarifyBiddingDocument> findByIdIn(Set<Long> id);

    Optional<ClarifyBiddingDocument> findByIdAndTypeInAndStateIsNull(Long id, Set<String> type);
    Optional<ClarifyBiddingDocument> findByIdAndTypeInAndStateIn(Long id, Set<String> types, Set<String> type);

    @Modifying
    @Query(value = "UPDATE ClarifyBiddingDocument d " +
            "SET d.state = :state " +
            "where d.id IN :ids " +
            "and d.state = :oldState " +
            "and d.responseDate is not null")
    void sendQuestionBuyer(String state, Set<Long> ids, String oldState);

    @Modifying
    @Query(value = "UPDATE ClarifyBiddingDocument d " +
            "SET d.state = :state, d.sendQuestionTime = :time " +
            "where d.id IN :ids " +
            "and d.state = :oldState ")
    void sendQuestionVendor(String state, Set<Long> ids, String oldState, Instant time);

    @Modifying
    @Query(value = "UPDATE ClarifyBiddingDocument d " +
            "SET d.state = :state " +
            "where d.id IN :ids " +
            "and d.state = :beforeState ")
    void sendAnswer(String state, Set<Long> ids, Set<String> beforeState);

    @Query(value = "SELECT MAX(d.number) FROM ClarifyBiddingDocument d where d.type = :type and d.biddingCode = :biddingCode")
    Long findByType(String type, String biddingCode);

    @Query(value = "SELECT d FROM ClarifyBiddingDocument d " +
            "where d.type = :type and d.biddingCode = :biddingCode " +
            "and d.createDate = " +
            "   (SELECT MAX(d.createDate) FROM ClarifyBiddingDocument d where d.type = :type and d.biddingCode = :biddingCode)")
    ClarifyBiddingDocument getLastResponseDate(String type, String biddingCode);

    @Modifying
    @Query(value = "UPDATE ClarifyBiddingDocument d " +
            "SET d.responseDate = :responseDate " +
            "where d.state IN :states " +
            "and (d.contentFileId IN :contentFileIds OR COALESCE(:contentFileIds, '#') = '#') " +
            "and d.biddingCode = :biddingCode " +
            "and d.type = :type " +
            "")
    void updateResponseDateHSDT(String biddingCode, Instant responseDate, Set<String> contentFileIds, String type, Set<String> states);

    List<ClarifyBiddingDocument> findByContentFileIdInAndTypeInAndStateIn(Set<String> contentFileIds, Set<String> type, Set<String> state);

    Optional<ClarifyBiddingDocument>findByCompanyIdAndStatusAndProcessInstanceId(Long id, Integer status, Long pid);
}