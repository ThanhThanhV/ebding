package com.xdp.repository;

import com.xdp.lib.repo.BaseRepo;
import com.xdp.model.History;
import com.xdp.model.PolicyAndDeploy;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;

import java.util.List;


@Repository
public interface PolicyAndDeployRepository extends BaseRepo<PolicyAndDeploy, String> {

    List<PolicyAndDeploy> findByBiddingId(String biddingId);
}