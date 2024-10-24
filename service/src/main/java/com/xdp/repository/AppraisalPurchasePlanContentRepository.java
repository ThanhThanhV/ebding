package com.xdp.repository;

import com.xdp.lib.repo.BaseRepo;
import com.xdp.model.AppraisalPurchasePlanContent;
import com.xdp.model.AprraisalVendorSelectionPlan;
import org.springframework.stereotype.Repository;

import java.util.List;


@Repository
public interface AppraisalPurchasePlanContentRepository extends BaseRepo<AppraisalPurchasePlanContent, Long> {
    AppraisalPurchasePlanContent findByCompanyIdAndIdAndStatus(Long companyId, Long id, Integer status);

    List<AppraisalPurchasePlanContent> findByCompanyIdAndAppraisalVendorSelectionPlanId(Long companyId, Long id);

    AppraisalPurchasePlanContent findByCompanyIdAndId(Long companyId, Long id);

}
