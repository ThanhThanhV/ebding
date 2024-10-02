package com.xdp.repository;

import com.xdp.lib.repo.BaseRepo;
import com.xdp.model.AppraisalBiddingDocument;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.Set;


@Repository
public interface AppraisalBiddingDocumentRepository extends JpaRepository<AppraisalBiddingDocument, String>, BaseRepo<AppraisalBiddingDocument, String> {

    Optional<AppraisalBiddingDocument> findByBiddingCodeAndBiddingDocumentIdAndStateIn(String biddingCode, String biddingDocumentCode, Set<String> state);

    List<AppraisalBiddingDocument> findByBiddingDocumentIdOrderByCreateDateDesc(String biddingDocumentId);

    Optional<AppraisalBiddingDocument> findByUuidAndStateIn(String id, Set<String> state);

    List<AppraisalBiddingDocument> findByBiddingDocumentIdInAndStateIn(Set<String> id, Set<String> state);
    Optional<AppraisalBiddingDocument> findByCompanyIdAndStatusAndProcessInstanceId(Long companyId,Integer status, Long id);
}