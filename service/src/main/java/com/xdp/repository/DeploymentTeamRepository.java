package com.xdp.repository;

import com.xdp.lib.repo.BaseRepo;
import com.xdp.model.PolicyDeployAndTeam;
import org.apache.ibatis.annotations.Param;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Set;


@Repository
public interface DeploymentTeamRepository extends BaseRepo<PolicyDeployAndTeam, String> {
    List<PolicyDeployAndTeam> findByBiddingIdAndPolicyDeployId(String biddingId, String policyDeployId);
    List<PolicyDeployAndTeam> findByPolicyDeployIdInAndDeploymentTeamId(List<String> policyDeployId, String DeploymentTeamId);
    List<PolicyDeployAndTeam> findByBiddingIdAndPolicyDeployIdIn(String biddingId, List<String> policyDeployId);
    List<PolicyDeployAndTeam> findByPrNumberIn(List<String> PrNumber);

    List<PolicyDeployAndTeam> findByPrNumberAndPolicyDeployForTeamId(String prNumber, String policyDeployForTeamId);
    List<PolicyDeployAndTeam> findByPolicyDeployIdAndDeploymentTeamId(String policyDeployForTeamId, String deploymentTeamId);

    List<PolicyDeployAndTeam> findByPolicyDeployIdAndStatus(String policyDeployId, Integer status);
    List<PolicyDeployAndTeam> findByPrNumber(String prNumber);

    @Query(value = "SELECT bd " +
            "from PolicyDeployAndTeam bd " +
            "where ((lower(bd.prNumber) like concat ('%', lower(:prNumber), '%') or COALESCE(:prNumber, '#') = '#')) " +
            "order by bd.createDate " +
            "DESC")
    List<PolicyDeployAndTeam> findByPrNumberLike(String prNumber);
    @Modifying
    void deleteByBiddingIdAndPolicyDeployId(String id, String policyDeployId);

    @Modifying
    void deleteByPrNumberAndPolicyDeployForTeamId(String prNumber, String policyDeployForTeamId);

    @Modifying
    void deleteByPolicyDeployForTeamId(String policyDeployForTeamId);

    @Query(value = "SELECT bd " +
            "from PolicyDeployAndTeam bd " +
            "where bd.biddingId = :biddingId " +
            "and (bd.policyDeployId = :policyDeployId) " +
            "and (bd.deploymentTeamId = :deploymentTeamId or COALESCE(:deploymentTeamId, '#') = '#') " +
            "order by bd.createDate " +
            "DESC")
    List<PolicyDeployAndTeam> findByBiddingIdAndPolicyDeployIdAndDeploymentTeamId(String biddingId, String policyDeployId, String deploymentTeamId);
    List<PolicyDeployAndTeam> findByBiddingIdAndDeploymentTeamId(String biddingId, String deploymentTeamId);

    @Query(value = "SELECT bd " +
            "from PolicyDeployAndTeam bd " +
            "where ((bd.policyDeployId = :policyDeployId or bd.policyDeployForTeamId = :policyDeployId) " +
            "and bd.prNumber is not null) " +
            "order by bd.createDate " +
            "DESC")
    List<PolicyDeployAndTeam> getAllWhereCreateFromPR(String policyDeployId);

    @Query(value = "SELECT bd " +
            "from PolicyDeployAndTeam bd " +
            "where bd.biddingId = :biddingId " +
            "and (bd.policyDeployId in (:policyDeployId)) " +
            "and (bd.deploymentTeamId = (:deploymentTeamId) or COALESCE(:deploymentTeamId, '#') = '#') " +
            "order by bd.createDate " +
            "DESC")
    List<PolicyDeployAndTeam> findByBiddingIdAndPolicyDeployIdInAndDeploymentTeamId(String biddingId, Set<String> policyDeployId, String deploymentTeamId);

    @Query(value = "SELECT bd " +
            "from PolicyDeployAndTeam bd " +
            "where ((bd.policyDeployId = :policyDeployId or bd.policyDeployForTeamId = :policyDeployId) " +
            "and bd.prNumber is not null) " +
            "and (bd.prNumber in (:prNumbers) or COALESCE(:prNumbers, '#') = '#') " +
            "order by bd.createDate " +
            "DESC")
    List<PolicyDeployAndTeam> getAllByPolicyAndPr(String policyDeployId, Set<String> prNumbers);

    @Query(value = "SELECT bd " +
            "from PolicyDeployAndTeam bd " +
            "where bd.biddingId = :biddingId" +
            " and bd.status = 1 " +
            " and bd.deploymentTeamId = 'TEAM_TYPE_EXPERT'")
    List<PolicyDeployAndTeam> findByCompanyIdAndBiddingId(@Param("biddingId") String biddingId);
}
