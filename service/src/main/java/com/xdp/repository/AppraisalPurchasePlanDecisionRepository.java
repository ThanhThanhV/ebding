package com.xdp.repository;

import com.xdp.lib.repo.BaseRepo;
import com.xdp.model.AppraisalPurchasePlanDecision;
import org.springframework.stereotype.Repository;

import java.util.List;


@Repository
public interface AppraisalPurchasePlanDecisionRepository extends BaseRepo<AppraisalPurchasePlanDecision, String> {
    AppraisalPurchasePlanDecision findByCompanyIdAndIdAndStatus(Long companyId, Long id, Integer status);

    List<AppraisalPurchasePlanDecision> findByCompanyIdAndAppraisalVendorSelectionPlanId(Long companyId, Long id);

    AppraisalPurchasePlanDecision findByCompanyIdAndId(Long companyId, Long id);
}
