package com.xdp.repository;

import com.xdp.lib.repo.BaseRepo;
import com.xdp.model.AppraisalBiddingDocument;
import com.xdp.model.NegotiationContractReport;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.Set;


@Repository
public interface NegotiationContractReportRepository extends JpaRepository<NegotiationContractReport, String>, BaseRepo<NegotiationContractReport, String> {
    Optional<NegotiationContractReport> findByTypeAndBiddingCode(String type, String biddingCode);
}