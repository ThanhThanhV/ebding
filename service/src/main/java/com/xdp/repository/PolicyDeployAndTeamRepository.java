package com.xdp.repository;

import com.xdp.lib.repo.BaseRepo;
import com.xdp.model.PolicyAndDeploy;
import com.xdp.model.PolicyDeployAndTeam;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;


@Repository
public interface PolicyDeployAndTeamRepository extends BaseRepo<PolicyDeployAndTeam, String> {
    List<PolicyDeployAndTeam> findByBiddingId(String biddingId);

    @Modifying
    void deleteByBiddingId(String id);
}