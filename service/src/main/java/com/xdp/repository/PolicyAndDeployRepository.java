package com.xdp.repository;

import com.xdp.lib.repo.BaseRepo;
import com.xdp.model.PolicyAndDeploy;
import com.xdp.model.PurchaseRequisition;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.Set;


@Repository
public interface PolicyAndDeployRepository extends BaseRepo<PolicyAndDeploy, Long> {

    List<PolicyAndDeploy> findByBiddingIdAndStatusOrderByCreateDateDesc(String biddingId, Integer status);

    List<PolicyAndDeploy> findByCompanyIdAndProcurementRequestCodeAndPadStateNotInAndStatus(Long companyId,
                                                                                              String procurementRequestCode,
                                                                                              List<String> padState,
                                                                                              Integer status);

    @Query(value = "select pad " +
            "from PolicyAndDeploy pad " +
            "where pad.companyId = :companyId " +
            "and pad.procurementRequestCode = (:procurementRequestCode) " +
            "and pad.biddingId is null " +
            "and pad.padState not in (:states) " +
            "and pad.status = 1 " +
            "order by pad.createDate desc")
    List<PolicyAndDeploy> listExistsByPrCode(Long companyId, List<String> states, String procurementRequestCode);

    @Query(value = "select pad " +
            "from PolicyAndDeploy pad " +
            "where pad.companyId = :companyId " +
            "and pad.biddingId is not null " +
            "and pad.procurementRequestCode = (:procurementRequestCode) " +
            "and pad.padState not in (:states) " +
            "and pad.status = 1 " +
            "order by pad.createDate desc")
    List<PolicyAndDeploy> listExistsByBiddingCode(Long companyId, List<String> states, String procurementRequestCode);

    Optional<PolicyAndDeploy> findById(Long id);
//    Optional<PolicyAndDeploy> deleteById(Long id);


    Optional<PolicyAndDeploy> findByCompanyIdAndStatusAndProcessInstanceId(Long cid, Integer status, Long id);

    List<PolicyAndDeploy> findByBiddingIdInAndPadStateInAndStatus(List<String> biddingId, List<String> state, Integer status);

    List<PolicyAndDeploy> findByBiddingIdAndPadStateInAndStatus(String biddingId, List<String> state, Integer status);

    List<PolicyAndDeploy> findByBiddingIdAndProcurementRequestCodeNotNullAndPadStateInAndStatus(String biddingPackageCode, List<String> state, Integer status);

    List<PolicyAndDeploy> findByBiddingIdAndPadStateAndTypeAndStatus(String biddingId, String state, String type, Integer status);

    List<PolicyAndDeploy> findByBiddingIdAndPadStateNotAndTypeAndStatus(String biddingId, String state, String type, Integer status);

    List<PolicyAndDeploy> findByBiddingIdAndPadStateInAndStatusOrderByCreateDateDesc(String biddingId, List<String> state, Integer status);

    Optional<PolicyAndDeploy> findByIdAndPadStateInAndStatus(Long id, List<String> state, Integer status);

    List<PolicyAndDeploy> findByIdInAndPadStateNotInAndStatus(Set<Long> id, Set<String> state, Integer status);

    Optional<PolicyAndDeploy> findByPrNumberAndPadStateInAndStatus(String prNumber, Set<String> state, Integer status);

    List<PolicyAndDeploy> findByPrNumberAndStatus(String prNumber, Integer status);

    Optional<PolicyAndDeploy> findByIdAndStatusOrderByCreateDateDesc(Long id, Integer status);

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

    List<PolicyAndDeploy> findByProcurementRequestCode(String procurementRequestCode);

    @Query(value = "select distinct p " +
            "from PolicyAndDeploy p " +
            "join ProcurementRequest pr " +
            "on pr.prCode = p.procurementRequestCode " +
            "where p.procurementRequestCode != null " +
            "and p.companyId = :companyId " +
            "and (p.padState in (:padState) or COALESCE(:padState, '#') = '#') " +
            "and (p.procurementRequestCode in (:procurementRequestCode) or COALESCE(:procurementRequestCode, '#') = '#' ) " +
            "and (:fromEmpty = 1 or p.createDate >= :from) " +
            "and (:toEmpty = 1 or p.createDate <= :to) " +
            "and (p.createBy in (:createBy) or COALESCE(:createBy, '#') = '#') " +
            " and ((lower(p.procurementRequestCode) like concat('%', lower(:search), '%') or COALESCE(:search, '#') = '#') " +
            " or (lower(pr.prName) like concat('%', lower(:search), '%') or COALESCE(:search, '#') = '#') ) ")
    List<PolicyAndDeploy> filterTaskForce(@Param("companyId") Long companyId,
                                          @Param("padState") List<String> padState,
                                          @Param("procurementRequestCode") List<String> procurementRequestCode,
                                          @Param("from") Instant from,
                                          @Param("fromEmpty") Integer fromEmpty,
                                          @Param("to") Instant to,
                                          @Param("toEmpty") Integer toEmpty,
                                          @Param("createBy") List<String> createBy,
                                          @Param("search") String search
    );
    List<PolicyAndDeploy> findByProcurementRequestCodeAndPadState(String procurementRequestCode, String padState);

}