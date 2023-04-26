package com.xdp.repository;

import com.xdp.lib.repo.BaseRepo;
import com.xdp.model.BpApprovalVendor;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface BpApprovalVendorRepository extends BaseRepo<BpApprovalVendor, String> {
    List<BpApprovalVendor> findByCompanyIdAndBiddingPackageApprovalIdAndStatus
            (Long companyId, String biddingPackageApprovalId, int status);
}
