package com.xdp.repository;

import com.xdp.lib.repo.BaseRepo;
import com.xdp.model.BiddingPackagePolicyDetail;

import java.util.List;

public interface BiddingPackagePolicyDetailRepo extends BaseRepo<BiddingPackagePolicyDetail, Long> {
    List<BiddingPackagePolicyDetail> findByBiddingPackagePolicyId(Long policyId);

    void deleteAllByBiddingId(String biddingId);
    void deleteByBiddingPackagePolicyId(Long policyId);

    void  deleteAllByBiddingPackagePolicyIdIn(List<Long> policyIds);

    List<BiddingPackagePolicyDetail> findByBiddingId(String biddingId);
    List<BiddingPackagePolicyDetail> findByBiddingIdAndBiddingPackagePolicyId(String biddingId, Long policyId);
}
