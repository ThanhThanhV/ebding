package com.xdp.repository;

import com.xdp.lib.repo.BaseRepo;
import com.xdp.model.NegotiationContractReportDetail;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.Set;


@Repository
public interface NegotiationContractReportDetailRepository extends JpaRepository<NegotiationContractReportDetail, String>, BaseRepo<NegotiationContractReportDetail, String> {
    List<NegotiationContractReportDetail> findByNegotiationContractReportId(String negotiationContractReportId);
    List<NegotiationContractReportDetail> findByNegotiationContractReportIdAndStatus(String negotiationContractReportId, Integer status);
    List<NegotiationContractReportDetail> findByNegotiationContractReportIdInAndStatus(Set<String> negotiationContractReportId, Integer status);
    List<NegotiationContractReportDetail> findByNegotiationContractReportIdInAndStatusAndAccept(Set<String> negotiationContractReportId, Integer status, String accept);
    List<NegotiationContractReportDetail> findByNegotiationContractReportIdInAndStatusAndIsUseAndPartCodeIn(Set<String> negotiationContractReportId, Integer status, Boolean isUse, Set<String> partCode);
    List<NegotiationContractReportDetail> findByNegotiationContractReportIdInAndStatusAndIsUse(Set<String> negotiationContractReportId, Integer status, Boolean isUse);
    List<NegotiationContractReportDetail> findByNegotiationContractReportIdInAndAcceptAndPartCodeAndStatus(Set<String> negotiationContractReportId, String accept, String partCode, Integer status);
    List<NegotiationContractReportDetail> findByNegotiationContractReportIdInAndAcceptAndStatus(Set<String> negotiationContractReportId, String accept, Integer status);
    List<NegotiationContractReportDetail> findByNegotiationContractReportIdInAndAcceptAndStatusAndPartCode
            (Set<String> negotiationContractReportId, String accept, Integer status, String partCode);
    List<NegotiationContractReportDetail> findByNegotiationContractReportIdInAndStatus(List<String> negotiationContractReportId, Integer status);
}