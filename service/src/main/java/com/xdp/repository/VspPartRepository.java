package com.xdp.repository;

import com.xdp.lib.repo.BaseRepo;
import com.xdp.model.VendorSelectionPlanPart;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.Set;

@Repository
public interface VspPartRepository extends BaseRepo<VendorSelectionPlanPart, String> {
    List<VendorSelectionPlanPart> findByCompanyIdAndVendorSelectionPlanId(Long companyId, String vendorSelectionPlanId);
    List<VendorSelectionPlanPart> findByVendorSelectionPlanId(String vendorSelectionPlanId);
    Optional<VendorSelectionPlanPart> findByCompanyIdAndVendorSelectionPlanIdAndPartCode
            (Long companyId, String vendorSelectionPlanId, String partCode);
    List<VendorSelectionPlanPart> findByBiddingPackageCodeAndPartCodeIn(String biddingPackageCode, Set<String> partCodes);
}
