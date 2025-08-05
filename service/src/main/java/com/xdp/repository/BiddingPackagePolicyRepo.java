package com.xdp.repository;

import com.xdp.lib.repo.BaseRepo;
import com.xdp.model.BiddingPackagePolicy;

import java.util.List;

public interface BiddingPackagePolicyRepo extends BaseRepo<BiddingPackagePolicy, Long> {
    List<BiddingPackagePolicy> findByBiddingId(String id);

    void deleteByBiddingId(String id);
}