package com.xdp.repository;

import com.xdp.lib.repo.BaseRepo;
import com.xdp.model.NegotiationContractReportDetail;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.Set;


@Repository
public interface NegotiationContractReportDetailRepository extends JpaRepository<NegotiationContractReportDetail, Long>, BaseRepo<NegotiationContractReportDetail, Long> {
    List<NegotiationContractReportDetail> findByNegotiationContractReportId(Long negotiationContractReportId);
    List<NegotiationContractReportDetail> findByNegotiationContractReportIdAndStatus(Long negotiationContractReportId, Integer status);
    List<NegotiationContractReportDetail> findByNegotiationContractReportIdInAndStatus(Set<Long> negotiationContractReportId, Integer status);
    List<NegotiationContractReportDetail> findByNegotiationContractReportIdInAndStatusAndAccept(Set<Long> negotiationContractReportId, Integer status, String accept);
    List<NegotiationContractReportDetail> findByNegotiationContractReportIdInAndStatusAndIsUseAndPartCodeIn(Set<Long> negotiationContractReportId, Integer status, Boolean isUse, Set<String> partCode);
    List<NegotiationContractReportDetail> findByNegotiationContractReportIdInAndStatusAndIsUse(Set<Long> negotiationContractReportId, Integer status, Boolean isUse);
    List<NegotiationContractReportDetail> findByNegotiationContractReportIdInAndAcceptAndPartCodeAndStatus(Set<Long> negotiationContractReportId, String accept, String partCode, Integer status);
    List<NegotiationContractReportDetail> findByNegotiationContractReportIdInAndAcceptAndStatus(Set<Long> negotiationContractReportId, String accept, Integer status);
    List<NegotiationContractReportDetail> findByNegotiationContractReportIdIn(Set<Long> negotiationContractReportId);
    List<NegotiationContractReportDetail> findByBiddingCodeIn(List<String> code);
    Optional<NegotiationContractReportDetail> findByBiddingCode(String code);
    List<NegotiationContractReportDetail> findByNegotiationContractReportIdInAndAcceptAndStatusAndPartCode
            (Set<Long> negotiationContractReportId, String accept, Integer status, String partCode);
    List<NegotiationContractReportDetail> findByNegotiationContractReportIdInAndStatus(List<Long> negotiationContractReportId, Integer status);

//    Optional<NegotiationContractReportDetail> findByNegotiationContractReportIdAndStatus(Long negotiationContractReportId, Long companyId);

}