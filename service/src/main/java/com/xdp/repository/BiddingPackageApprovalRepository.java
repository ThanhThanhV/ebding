package com.xdp.repository;

import com.xdp.lib.repo.BaseRepo;
import com.xdp.model.BiddingPackageApproval;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface BiddingPackageApprovalRepository extends BaseRepo<BiddingPackageApproval, String> {
    Optional<BiddingPackageApproval> findByCompanyIdAndIdAndStatus(Long companyId, String id, int status);
    List<BiddingPackageApproval> findByCompanyIdAndBiddingPackageCodeAndStatus
            (Long companyId, String biddingPackageCode, int status);
}
