package com.xdp.repository;

import com.xdp.lib.repo.BaseRepo;
import com.xdp.model.BiddingPackageLetterVendor;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface BpLetterVendorRepository extends BaseRepo<BiddingPackageLetterVendor, String> {
    List<BiddingPackageLetterVendor> findAllByCompanyIdAndBiddingPackageLetterIdAndStatus
            (Long companyId, String biddingPackageLetterId, int status);
}
