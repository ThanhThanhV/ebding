package com.xdp.repository;

import com.xdp.lib.repo.BaseRepo;
import com.xdp.model.EstimateAppraisal;
import com.xdp.model.EstimateAppraisalDecision;
import org.springframework.stereotype.Repository;

@Repository
public interface EstimateAppraisalDecisionRepository extends BaseRepo<EstimateAppraisalDecision, String> {
}
