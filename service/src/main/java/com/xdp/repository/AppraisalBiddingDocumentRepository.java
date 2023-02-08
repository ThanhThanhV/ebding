package com.xdp.repository;

import com.xdp.lib.repo.BaseRepo;
import com.xdp.model.AppraisalBiddingDocument;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;


@Repository
public interface AppraisalBiddingDocumentRepository extends JpaRepository<AppraisalBiddingDocument, String>, BaseRepo<AppraisalBiddingDocument, String> {

    Optional<AppraisalBiddingDocument> getByBiddingCodeAndBiddingDocumentCode(String biddingCode, String biddingDocumentCode);
}