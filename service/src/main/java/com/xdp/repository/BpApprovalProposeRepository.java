package com.xdp.repository;

import com.xdp.lib.repo.BaseRepo;
import com.xdp.model.BpApprovalPropose;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface BpApprovalProposeRepository extends BaseRepo<BpApprovalPropose, String> {
    List<BpApprovalPropose> findByCompanyIdAndBiddingPackageApprovalIdAndStatus
            (Long companyId, String biddingPackageApprovalId, int status);
}
