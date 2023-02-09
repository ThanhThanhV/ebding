package com.xdp.repository;

import com.xdp.lib.repo.BaseRepo;
import com.xdp.model.EstimateAppraisal;
import com.xdp.model.EstimateAppraisalDecision;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface EstimateAppraisalDecisionRepository extends BaseRepo<EstimateAppraisalDecision, String> {
    List<EstimateAppraisalDecision> findAllByCompanyIdAndEstimateAppraisalIdAndStatus
            (Long companyId, String estimateAppraisalId, int status);
}
