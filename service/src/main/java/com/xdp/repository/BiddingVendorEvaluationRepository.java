package com.xdp.repository;

import com.xdp.lib.repo.BaseRepo;
import com.xdp.model.BiddingVendorEvaluation;
import org.apache.ibatis.annotations.Param;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface BiddingVendorEvaluationRepository extends JpaRepository<BiddingVendorEvaluation, Long>, BaseRepo<BiddingVendorEvaluation, Long> {

    List<BiddingVendorEvaluation> findByBidEvaluationResultSummaryId(Long bidEvaluationResultSummaryId);

    // Thêm method này để tìm theo resultSummaryId và vendorCode
    @Query("SELECT e FROM BiddingVendorEvaluation e WHERE " +
            "e.bidEvaluationResultSummaryId = :bidEvaluationResultSummaryId AND " +
            "e.vendorCode = :vendorCode AND " +
            "e.status = 1")
    Optional<BiddingVendorEvaluation> findByBidEvaluationResultSummaryIdAndVendorCode(
            @Param("bidEvaluationResultSummaryId") Long bidEvaluationResultSummaryId,
            @Param("vendorCode") String vendorCode);
}