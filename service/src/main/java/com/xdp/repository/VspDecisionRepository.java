package com.xdp.repository;

import com.xdp.lib.repo.BaseRepo;
import com.xdp.model.VendorSelectionPlanDecision;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface VspDecisionRepository extends BaseRepo<VendorSelectionPlanDecision, String> {
    List<VendorSelectionPlanDecision> findByCompanyIdAndVendorSelectionPlanId(Long companyId, String vendorSelectionPlanId);
}
