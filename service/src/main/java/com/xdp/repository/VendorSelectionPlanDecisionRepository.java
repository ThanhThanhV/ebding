package com.xdp.repository;

import com.xdp.lib.repo.BaseRepo;
import com.xdp.model.VendorSelectionPlan;
import com.xdp.model.VendorSelectionPlanDecision;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface VendorSelectionPlanDecisionRepository extends BaseRepo<VendorSelectionPlanDecision, String> {
    List<VendorSelectionPlanDecision> findByCompanyIdAndVendorSelectionPlanIdAndStatus(
            Long companyId, String vendorSelectionPLanId , Integer status);
}
