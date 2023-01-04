package com.xdp.repository;

import com.xdp.lib.repo.BaseRepo;
import com.xdp.model.VendorSelectionPlanPart;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface VspPartRepository extends BaseRepo<VendorSelectionPlanPart, String> {
    List<VendorSelectionPlanPart> findByCompanyIdAndVendorSelectionPlanId(Long companyId, String vendorSelectionPlanId);
}
