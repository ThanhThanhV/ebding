package com.xdp.repository;

import com.xdp.lib.repo.BaseRepo;
import com.xdp.model.NegotiationContractReportDetail;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;


@Repository
public interface NegotiationContractReportDetailRepository extends JpaRepository<NegotiationContractReportDetail, String>, BaseRepo<NegotiationContractReportDetail, String> {
    List<NegotiationContractReportDetail> findByNegotiationContractReportId(String negotiationContractReportId);
    Optional<NegotiationContractReportDetail> findByNegotiationContractReportIdAndStatus(String negotiationContractReportId, Integer status);
    List<NegotiationContractReportDetail> findByNegotiationContractReportIdInAndStatus(List<String> negotiationContractReportId, Integer status);
}