package com.xdp.repository;

import com.xdp.lib.repo.BaseRepo;
import com.xdp.model.AppraisalBiddingDocument;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.Set;


@Repository
public interface AppraisalBiddingDocumentRepository extends JpaRepository<AppraisalBiddingDocument, Long>, BaseRepo<AppraisalBiddingDocument, Long> {

    Optional<AppraisalBiddingDocument> findByBiddingCodeAndBiddingDocumentIdAndPpStateIn(String biddingCode, Long biddingDocumentId, Set<String> state);

    List<AppraisalBiddingDocument> findByBiddingDocumentIdOrderByCreateDateDesc(Long biddingDocumentId);

    Optional<AppraisalBiddingDocument> findByIdAndPpStateIn(Long id, Set<String> state);

    List<AppraisalBiddingDocument> findAllByBiddingDocumentIdInAndPpStateIn(Set<Long> id, Set<String> state);

    Optional<AppraisalBiddingDocument> findByCompanyIdAndStatusAndProcessInstanceId(Long companyId, Integer status, Long id);

    List<AppraisalBiddingDocument> findByCompanyIdAndProcessInstanceId(Long companyId, Long processInstanceId);

    Optional<AppraisalBiddingDocument> findById(Long id);
    List<AppraisalBiddingDocument> findByBiddingCodeIn(List<String> biddingCode);

    Optional<AppraisalBiddingDocument> findFirstByBiddingDocumentId(Long biddingDocumentId);

}