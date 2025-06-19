package com.xdp.repository;

import com.xdp.lib.repo.BaseRepo;
import com.xdp.model.BiddingVendorEvaluation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface BiddingVendorEvaluationRepository extends JpaRepository<BiddingVendorEvaluation, Long>, BaseRepo<BiddingVendorEvaluation, Long> {

    List<BiddingVendorEvaluation> findByBidEvaluationResultSummaryId(Long bidEvaluationResultSummaryId);

//    @Query("SELECT e FROM BiddingVendorEvaluation e WHERE " +
//            "e.biddingDocumentId = :biddingDocumentId AND " +
//            "e.vendorCode = :vendorCode AND " +
//            "e.companyId = :companyId AND " +
//            "e.status = :status")
//    Optional<BiddingVendorEvaluation> findByBiddingDocumentIdAndVendorCodeAndCompanyIdAndStatus(
//            @Param("biddingDocumentId") Long biddingDocumentId,
//            @Param("vendorCode") String vendorCode,
//            @Param("companyId") Long companyId,
//            @Param("status") Integer status);
}