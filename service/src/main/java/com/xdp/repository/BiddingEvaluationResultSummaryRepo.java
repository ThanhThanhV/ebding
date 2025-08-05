package com.xdp.repository;

import com.xdp.lib.repo.BaseRepo;
import com.xdp.model.BiddingEvaluationResultSummary;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface BiddingEvaluationResultSummaryRepo extends JpaRepository<BiddingEvaluationResultSummary, Long>, BaseRepo<BiddingEvaluationResultSummary, Long> {
    boolean existsByBiddingCode(String biddingCode);
    BiddingEvaluationResultSummary findByBiddingCode(String biddingCode);

    Optional<BiddingEvaluationResultSummary> findByCompanyIdAndStatusAndProcessInstanceId(Long cid, Integer activeStatus, long processInstanceId);
}