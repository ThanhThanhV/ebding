package com.xdp.repository;

import com.xdp.model.NegotiationLetterDetail;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface NegotiationLetterDetailRepository extends JpaRepository<NegotiationLetterDetail, Long> {

    Optional<NegotiationLetterDetail> findByNegotiationContractReportIdAndStatus(Long reportId, Integer status);

    void deleteByNegotiationContractReportIdAndStatus(Long reportId, Integer status);
}