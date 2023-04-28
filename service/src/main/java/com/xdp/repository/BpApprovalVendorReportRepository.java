package com.xdp.repository;

import com.xdp.lib.repo.BaseRepo;
import com.xdp.model.BpApprovalVendorReport;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface BpApprovalVendorReportRepository extends BaseRepo<BpApprovalVendorReport, String> {
    List<BpApprovalVendorReport> findByCompanyIdAndBiddingPackageApprovalIdAndStatus
            (Long companyId, String biddingPackageApprovalId, int status);
}
