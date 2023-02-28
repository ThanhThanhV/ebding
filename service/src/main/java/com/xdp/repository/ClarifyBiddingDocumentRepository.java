package com.xdp.repository;

import com.xdp.lib.repo.BaseRepo;
import com.xdp.model.ClarifyBiddingDocument;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.Set;


@Repository
public interface ClarifyBiddingDocumentRepository extends JpaRepository<ClarifyBiddingDocument, String>, BaseRepo<ClarifyBiddingDocument, String> {

    List<ClarifyBiddingDocument> findByBiddingCodeAndStateIn(String biddingCode, Set<String> state);

    List<ClarifyBiddingDocument> findByBiddingCodeOrderByCreateDateDesc(String biddingDocumentId);

    Optional<ClarifyBiddingDocument> findByIdAndTypeAndStateIn(String id, String type, Set<String> state);

    Optional<ClarifyBiddingDocument> findByIdAndTypeAndStateIsNull(String id, String type);
    Optional<ClarifyBiddingDocument> findByIdAndTypeInAndStateIsNull(String id, Set<String> type);

}