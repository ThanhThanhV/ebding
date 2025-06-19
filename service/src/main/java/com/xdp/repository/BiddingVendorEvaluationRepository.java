package com.xdp.repository;

import com.xdp.lib.repo.BaseRepo;
import com.xdp.model.BiddingVendorEvaluation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface BiddingVendorEvaluationRepository extends JpaRepository<BiddingVendorEvaluation, Long>, BaseRepo<BiddingVendorEvaluation, Long> {

    @Query("SELECT e FROM BiddingVendorEvaluation e WHERE " +
            "e.biddingDocumentId = :biddingDocumentId AND " +
            "e.companyId = :companyId AND " +
            "e.status = :status")
    List<BiddingVendorEvaluation> findByBiddingDocumentIdAndCompanyIdAndStatus(
            @Param("biddingDocumentId") Long biddingDocumentId,
            @Param("companyId") Long companyId,
            @Param("status") Integer status);

    @Query("SELECT e FROM BiddingVendorEvaluation e WHERE " +
            "e.biddingDocumentId = :biddingDocumentId AND " +
            "e.vendorCode = :vendorCode AND " +
            "e.companyId = :companyId AND " +
            "e.status = :status")
    Optional<BiddingVendorEvaluation> findByBiddingDocumentIdAndVendorCodeAndCompanyIdAndStatus(
            @Param("biddingDocumentId") Long biddingDocumentId,
            @Param("vendorCode") String vendorCode,
            @Param("companyId") Long companyId,
            @Param("status") Integer status);

    @Modifying
    @Query("UPDATE BiddingVendorEvaluation e SET e.status = 0 WHERE " +
            "e.biddingDocumentId = :biddingDocumentId AND " +
            "e.companyId = :companyId AND " +
            "e.status = :status")
    void deleteByBiddingDocumentIdAndCompanyIdAndStatus(
            @Param("biddingDocumentId") Long biddingDocumentId,
            @Param("companyId") Long companyId,
            @Param("status") Integer status);

    @Query("SELECT DISTINCT e.vendorCode FROM BiddingVendorEvaluation e " +
            "WHERE e.biddingDocumentId = :biddingDocumentId AND " +
            "e.companyId = :companyId AND " +
            "e.status = :status")
    List<String> findDistinctVendorCodesByBiddingDocumentIdAndCompanyId(
            @Param("biddingDocumentId") Long biddingDocumentId,
            @Param("companyId") Long companyId,
            @Param("status") Integer status);
}