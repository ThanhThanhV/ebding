package com.xdp.repository;

import com.xdp.lib.repo.BaseRepo;
import com.xdp.model.BiddingDocumentPart;
import com.xdp.model.Document;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;


@Repository
public interface BiddingDocumentPartRepository extends JpaRepository<BiddingDocumentPart, String>, BaseRepo<BiddingDocumentPart, String> {
    List<BiddingDocumentPart> findByBiddingDocumentList(String biddingDocumentId);
    Optional<BiddingDocumentPart> findByBiddingDocumentId(String biddingDocumentId);
}