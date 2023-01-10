package com.xdp.repository;

import com.xdp.lib.repo.BaseRepo;
import com.xdp.model.BiddingDocument;
import com.xdp.model.Document;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;


@Repository
public interface BiddingDocumentRepository extends JpaRepository<BiddingDocument, String>, BaseRepo<BiddingDocument, String> {
    Optional<BiddingDocument> findByBiddingId(String biddingId);

}