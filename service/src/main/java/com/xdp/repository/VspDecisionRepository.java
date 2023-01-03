package com.xdp.repository;

import com.xdp.lib.repo.BaseRepo;
import com.xdp.model.VendorSelectionPlanDecision;
import org.springframework.stereotype.Repository;

@Repository
public interface VspDecisionRepository extends BaseRepo<VendorSelectionPlanDecision, String> {
}
