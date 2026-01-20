package com.xdp.repository;

import com.xdp.lib.repo.BaseRepo;
import com.xdp.model.BiddingPackagePolicy;

import java.util.List;
import java.util.Optional;

public interface BiddingPackagePolicyRepo extends BaseRepo<BiddingPackagePolicy, Long> {
    List<BiddingPackagePolicy> findByBiddingId(String id);
    Optional<BiddingPackagePolicy> findByBiddingIdAndCode(String id, String code);

    void deleteByBiddingId(String id);
}