package com.xdp.repository;

import com.xdp.lib.repo.BaseRepo;
import com.xdp.model.BpApprovalVendor;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface BpApprovalVendorRepository extends BaseRepo<BpApprovalVendor, Long> {
    List<BpApprovalVendor> findByCompanyIdAndBiddingPackageApprovalIdAndStatus
            (Long companyId, Long biddingPackageApprovalId, int status);
}
