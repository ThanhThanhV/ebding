package com.xdp.repository;

import com.xdp.lib.repo.BaseRepo;
import com.xdp.model.PolicyAndDeploy;
import com.xdp.model.PolicyAndDeployForTeam;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;


@Repository
public interface PolicyAndDeployForTeamRepository extends BaseRepo<PolicyAndDeployForTeam, String> {
    Optional<PolicyAndDeployForTeam> findByPrNumber(String prNumber);
}