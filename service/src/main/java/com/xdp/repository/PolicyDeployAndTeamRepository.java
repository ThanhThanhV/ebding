package com.xdp.repository;

import com.xdp.lib.repo.BaseRepo;
import com.xdp.model.PolicyDeployAndTeam;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.Set;


@Repository
public interface PolicyDeployAndTeamRepository extends BaseRepo<PolicyDeployAndTeam, String> {
    List<PolicyDeployAndTeam> findByBiddingIdAndPolicyDeployId(String biddingId, String policyDeployId);

    List<PolicyDeployAndTeam> findByPrNumberAndPolicyDeployForTeamId(String prNumber, String policyDeployForTeamId);

    List<PolicyDeployAndTeam> findByPolicyDeployIdAndStatus(String policyDeployId, Integer status);
    List<PolicyDeployAndTeam> findByPrNumber(String prNumber);
    @Modifying
    void deleteByBiddingIdAndPolicyDeployId(String id, String policyDeployId);

    @Modifying
    void deleteByPrNumber(String prNumber);
}