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
public interface PolicyAndDeployRepository extends BaseRepo<PolicyAndDeploy, Long> {

    List<PolicyAndDeploy> findByBiddingIdAndStatusOrderByCreateDateDesc(String biddingId, Integer status);
    Optional<PolicyAndDeploy> findByUuid(String id);
    Optional<PolicyAndDeploy> deleteByUuid(String id);


    Optional<PolicyAndDeploy> findByCompanyIdAndStatusAndProcessInstanceId(Long cid , Integer status , Long id);

    List<PolicyAndDeploy> findByBiddingIdInAndPadStateInAndStatus(List<String> biddingId, List<String> state, Integer status);
    List<PolicyAndDeploy> findByBiddingIdAndPadStateInAndStatus(String biddingId, List<String> state, Integer status);
    List<PolicyAndDeploy> findByBiddingIdAndPadStateAndTypeAndStatus(String biddingId, String state, String type, Integer status);
    List<PolicyAndDeploy> findByBiddingIdAndPadStateNotAndTypeAndStatus(String biddingId, String state, String type, Integer status);
    List<PolicyAndDeploy> findByBiddingIdAndPadStateInAndStatusOrderByCreateDateDesc(String biddingId, List<String> state, Integer status);
    Optional<PolicyAndDeploy> findByUuidAndPadStateInAndStatus(String id, List<String> state, Integer status);
    List<PolicyAndDeploy> findByUuidInAndPadStateNotInAndStatus(Set<String> id, Set<String> state, Integer status);
    Optional<PolicyAndDeploy> findByPrNumberAndPadStateInAndStatus(String prNumber, Set<String> state, Integer status);

    List<PolicyAndDeploy> findByPrNumberAndStatus(String prNumber, Integer status);

    Optional<PolicyAndDeploy> findByUuidAndStatusOrderByCreateDateDesc(String id, Integer status);

    Optional<PolicyAndDeploy> findByPrNumberAndPadStateAndStatus(String prNumber, String state, Integer status);

    Optional<PolicyAndDeploy> findByBiddingIdAndPadStateNotInAndRefIsNullAndStatus(String biddingId, List<String> state, Integer status);

    Optional<PolicyAndDeploy> findByPrNumberAndStateNotInAndRefIsNull(String biddingId, List<String> state);
    List<PolicyAndDeploy> findByPrNumberAndPadStateNotInAndStatusOrderByCreateDateDesc(String biddingId, List<String> state, Integer status);

    List<PolicyAndDeploy> findByPrNumberInAndPadStateInAndStatus(Set<String> prNumber, Set<String> state, Integer status);
    List<PolicyAndDeploy> findByPrNumberInAndPadStateInAndStatusOrderByCreateDateDesc(Set<String> prNumber, Set<String> state, Integer status);
    List<PolicyAndDeploy> findByBiddingIdAndPadStateAndTeamsLike(String biddingId, String state, String teams);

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

    List<PolicyAndDeploy> findByCompanyIdAndBiddingId(Long companyId, String biddingPackageCode);
}