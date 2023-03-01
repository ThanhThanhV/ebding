package com.xdp.repository;

import com.xdp.lib.repo.BaseRepo;
import com.xdp.model.ClarifyBiddingDocument;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.Date;
import java.util.List;
import java.util.Optional;
import java.util.Set;


@Repository
public interface ClarifyBiddingDocumentRepository extends JpaRepository<ClarifyBiddingDocument, String>, BaseRepo<ClarifyBiddingDocument, String> {

    List<ClarifyBiddingDocument> findByBiddingCodeAndStateIn(String biddingCode, Set<String> state);

    List<ClarifyBiddingDocument> findByBiddingCodeAndTypeAndVendorId(String biddingCode, String type, String vendorId);
    List<ClarifyBiddingDocument> findByBiddingCodeAndType(String biddingCode, String type);

    Optional<ClarifyBiddingDocument> findByIdAndTypeAndStateIn(String id, String type, Set<String> state);

    Optional<ClarifyBiddingDocument> findByIdAndTypeAndStateIsNull(String id, String type);
    Optional<ClarifyBiddingDocument> findByIdAndTypeInAndStateIsNull(String id, Set<String> type);

    @Modifying
    @Query(value = "UPDATE ClarifyBiddingDocument d " +
            "SET d.state = :state " +
            "where d.id IN :ids " +
            "and d.state IS NULL")
    void sendQuestion(String state, Set<String> ids);

    @Modifying
    @Query(value = "UPDATE ClarifyBiddingDocument d " +
            "SET d.state = :state " +
            "where d.id IN :ids " +
            "and d.state = :beforeState ")
    void sendAnswer(String state, Set<String> ids, Set<String> beforeState);

}