package com.xdp.repository;

import com.xdp.lib.repo.BaseRepo;
import com.xdp.model.History;
import com.xdp.model.PolicyAndDeploy;
import com.xdp.model.TemplateGroup;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.Set;


@Repository
public interface PolicyAndDeployRepository extends BaseRepo<PolicyAndDeploy, String> {

    List<PolicyAndDeploy> findByBiddingIdOrderByCreateDateDesc(String biddingId);
    List<PolicyAndDeploy> findByBiddingIdAndStateIn(String biddingId, List<String> state);
    Optional<PolicyAndDeploy> findByIdAndStateIn(String biddingId, List<String> state);
    Optional<PolicyAndDeploy> findByPrNumberAndStateIn(String prNumber, Set<String> state);

    List<PolicyAndDeploy> findByPrNumber(String prNumber);

    Optional<PolicyAndDeploy> findByPrNumberAndState(String prNumber, String state);

    Optional<PolicyAndDeploy> findByBiddingIdAndStateNotInAndRefIsNull(String biddingId, List<String> state);

    List<PolicyAndDeploy> findByPrNumberInAndStateIn(Set<String> prNumber, Set<String> state);

    @Query(value = "select tg " +
            "from PolicyAndDeploy tg " +
            "where (lower(tg.teams) like concat ('%', lower(:teams), '%') or COALESCE(:teams, '#') = '#') " +
            "")
    Optional<PolicyAndDeploy> checkTeamCreated(String teams);

}