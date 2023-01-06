package com.xdp.repository;

import com.xdp.lib.repo.BaseRepo;
import com.xdp.model.PolicyAndDeploy;
import com.xdp.model.PolicyDeployAndTeam;
import com.xdp.model.PolicyDeployAndVendor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;


@Repository
public interface PolicyDeployAndVendorRepository extends BaseRepo<PolicyDeployAndVendor, String> {
    List<PolicyDeployAndVendor> findByBiddingIdAndPolicyDeployId(String biddingId, String policyDeployId);

    @Modifying
    void deleteByBiddingIdAndPolicyDeployId(String id, String policyDeployId);
}