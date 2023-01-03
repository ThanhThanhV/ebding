package com.xdp.repository;

import com.xdp.lib.repo.BaseRepo;
import com.xdp.model.VendorSelectionPlanPart;
import org.springframework.stereotype.Repository;

@Repository
public interface VspPartRepository extends BaseRepo<VendorSelectionPlanPart, String> {
}
