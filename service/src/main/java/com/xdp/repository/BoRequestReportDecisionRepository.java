package com.xdp.repository;

import com.xdp.lib.repo.BaseRepo;
import com.xdp.model.BoRequestReportDecision;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface BoRequestReportDecisionRepository extends BaseRepo<BoRequestReportDecision, String> {
    List<BoRequestReportDecision> findAllByCompanyIdAndBiddingOpenRequestIdAndStatus
            (Long companyId, String bidOpenRequestReportId, int status);
}
