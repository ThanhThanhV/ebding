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
    List<PolicyDeployAndTeam> findByBiddingIdAndPolicyDeployId(String biddingId, long policyDeployId);
    List<PolicyDeployAndTeam> findByPolicyDeployIdInAndDeploymentTeamId(List<Long> policyDeployId, String DeploymentTeamId);
    List<PolicyDeployAndTeam> findByBiddingIdAndPolicyDeployIdIn(String biddingId, List<Long> policyDeployId);
    List<PolicyDeployAndTeam> findByPrNumberIn(List<String> PrNumber);

    List<PolicyDeployAndTeam> findByBiddingId(String biddingId);

    List<PolicyDeployAndTeam> findByPrNumberAndPolicyDeployForTeamId(String prNumber, Long policyDeployForTeamid);
    List<PolicyDeployAndTeam> findByPolicyDeployIdAndDeploymentTeamId(Long policyDeployForTeamid, String deploymentTeamId);

    List<PolicyDeployAndTeam> findByPolicyDeployIdAndStatus(Long policyDeployId, Integer status);
    List<PolicyDeployAndTeam> findByPrNumber(String prNumber);

    @Query(value = "SELECT bd " +
            "from PolicyDeployAndTeam bd " +
            "where ((lower(bd.prNumber) like concat ('%', lower(:prNumber), '%') or COALESCE(:prNumber, '#') = '#')) " +
            "order by bd.createDate " +
            "DESC")
    List<PolicyDeployAndTeam> findByPrNumberLike(String prNumber);
    @Modifying
    void deleteByBiddingIdAndPolicyDeployId(String id, long policyDeployId);

    @Modifying
    void deleteByPrNumberAndPolicyDeployForTeamId(String prNumber, Long policyDeployForTeamId);

    @Modifying
    void deleteByPolicyDeployForTeamId(Long policyDeployForTeamId);

    @Query(value = "SELECT bd " +
            "from PolicyDeployAndTeam bd " +
            "where bd.biddingId = :biddingId " +
            "and (bd.policyDeployId = :policyDeployId) " +
            "and (bd.deploymentTeamId = :deploymentTeamId or COALESCE(:deploymentTeamId, '#') = '#') " +
            "order by bd.createDate " +
            "DESC")
    List<PolicyDeployAndTeam> findByBiddingIdAndPolicyDeployIdAndDeploymentTeamId(String biddingId, long policyDeployId, String deploymentTeamId);
    List<PolicyDeployAndTeam> findByBiddingIdAndDeploymentTeamId(String biddingId, String deploymentTeamId);

    @Query(value = "SELECT bd " +
            "from PolicyDeployAndTeam bd " +
            "where ((bd.policyDeployId = :policyDeployId or bd.policyDeployForTeamId = :policyDeployId) " +
            "and bd.prNumber is not null) " +
            "order by bd.createDate " +
            "DESC")
    List<PolicyDeployAndTeam> getAllWhereCreateFromPR(long policyDeployId);

    @Query(value = "SELECT bd " +
            "from PolicyDeployAndTeam bd " +
            "where bd.biddingId = :biddingId " +
            "and (bd.policyDeployId in (:policyDeployId)) " +
            "and (bd.deploymentTeamId = (:deploymentTeamId) or COALESCE(:deploymentTeamId, '#') = '#') " +
            "order by bd.createDate " +
            "DESC")
    List<PolicyDeployAndTeam> findByBiddingIdAndPolicyDeployIdInAndDeploymentTeamId(String biddingId, Set<Long> policyDeployId, String deploymentTeamId);

    @Query(value = "SELECT bd " +
            "from PolicyDeployAndTeam bd " +
            "where ((bd.policyDeployId = :policyDeployId or bd.policyDeployForTeamId = :policyDeployId) " +
            "and bd.prNumber is not null) " +
            "and (bd.prNumber in (:prNumbers) or COALESCE(:prNumbers, '#') = '#') " +
            "order by bd.createDate " +
            "DESC")
    List<PolicyDeployAndTeam> getAllByPolicyAndPr(Long policyDeployId, Set<String> prNumbers);

    @Query(value = "SELECT bd " +
            "from PolicyDeployAndTeam bd " +
            "where bd.biddingId = :biddingId" +
            " and bd.status = 1 " +
            " and bd.deploymentTeamId = 'TEAM_TYPE_EXPERT'")
    List<PolicyDeployAndTeam> findByCompanyIdAndBiddingId(@Param("biddingId") String biddingId);
}
