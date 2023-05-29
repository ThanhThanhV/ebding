package com.xdp.repository;

import com.xdp.lib.repo.BaseRepo;
import com.xdp.model.BiddingPackagePart;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface BpPartRepository extends BaseRepo<BiddingPackagePart, String> {
    List<BiddingPackagePart> findByCompanyIdAndBiddingPackageCodeAndStatus(Long companyId, String biddingPackageCode, int status);
}
