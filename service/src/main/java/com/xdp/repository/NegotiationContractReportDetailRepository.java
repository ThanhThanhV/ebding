package com.xdp.repository;

import com.xdp.lib.repo.BaseRepo;
import com.xdp.model.NegotiationContractReportDetail;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;


@Repository
public interface NegotiationContractReportDetailRepository extends JpaRepository<NegotiationContractReportDetail, String>, BaseRepo<NegotiationContractReportDetail, String> {
    List<NegotiationContractReportDetail> findByNegotiationContractReportId(String negotiationContractReportId);
}