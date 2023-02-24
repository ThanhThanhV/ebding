package com.xdp.repository;

import com.xdp.lib.repo.BaseRepo;
import com.xdp.model.PolicyAndDeploy;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.Set;


@Repository
public interface PolicyAndDeployRepository extends BaseRepo<PolicyAndDeploy, String> {

    List<PolicyAndDeploy> findByBiddingIdOrderByCreateDateDesc(String biddingId);

    List<PolicyAndDeploy> findByBiddingIdInAndStateIn(List<String> biddingId, List<String> state);
    List<PolicyAndDeploy> findByBiddingIdAndStateIn(String biddingId, List<String> state);
    List<PolicyAndDeploy> findByBiddingIdAndStateAndType(String biddingId, String state, String type);
    List<PolicyAndDeploy> findByBiddingIdAndStateNotAndType(String biddingId, String state, String type);
    List<PolicyAndDeploy> findByBiddingIdAndStateInOrderByCreateDateDesc(String biddingId, List<String> state);
    Optional<PolicyAndDeploy> findByIdAndStateIn(String id, List<String> state);
    List<PolicyAndDeploy> findByIdInAndStateNotIn(Set<String> id, Set<String> state);
    Optional<PolicyAndDeploy> findByPrNumberAndStateIn(String prNumber, Set<String> state);

    List<PolicyAndDeploy> findByPrNumber(String prNumber);

    Optional<PolicyAndDeploy> findByIdOrderByCreateDateDesc(String id);

    Optional<PolicyAndDeploy> findByPrNumberAndState(String prNumber, String state);

    Optional<PolicyAndDeploy> findByBiddingIdAndStateNotInAndRefIsNull(String biddingId, List<String> state);

    Optional<PolicyAndDeploy> findByPrNumberAndStateNotInAndRefIsNull(String biddingId, List<String> state);
    List<PolicyAndDeploy> findByPrNumberAndStateNotInOrderByCreateDateDesc(String biddingId, List<String> state);

    List<PolicyAndDeploy> findByPrNumberInAndStateIn(Set<String> prNumber, Set<String> state);
    List<PolicyAndDeploy> findByPrNumberInAndStateInOrderByCreateDateDesc(Set<String> prNumber, Set<String> state);

    @Query(value = "select pad " +
            "from PolicyAndDeploy pad " +
            "where pad.companyId = :companyId " +
            "and pad.prNumber like (:prNumber) " +
            "and pad.status = 1 " +
            "order by pad.createDate desc")
    List<PolicyAndDeploy> findEstimationTeamsPrNumber(Long companyId, String prNumber);

    @Query(value = "select pad " +
            "from PolicyAndDeploy pad " +
            "where pad.companyId = :companyId " +
            "and pad.prNumber like (:prNumber) " +
            "and pad.status = 1 " +
            "order by pad.createDate desc")
    List<PolicyAndDeploy> findEstimationTeamsPrNumbersV2(Long companyId, List<String> prNumber);

    @Modifying
    void deleteByBiddingId(String biddingId);
}