package com.xdp.repository;

import com.xdp.dto.BiddingFormInterface;
import com.xdp.lib.repo.BaseRepo;
import com.xdp.model.EvaluationForm;
import org.apache.ibatis.annotations.Param;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.Set;

@Repository
public interface EvaluationFormRepository extends BaseRepo<EvaluationForm, String> {
    boolean existsByCompanyIdAndBiddingCodeAndStatusAndStateNot(Long companyId, String biddingCode, int status, String state);

    Optional<EvaluationForm> findByCompanyIdAndIdAndStatus(Long companyId, String id, int status);

    @Query(value = "SELECT DISTINCT d " +
            "from EvaluationForm d " +
            "left join Share s " +
            "on s.status = 1 and  ((d.id = s.refId and s.refType = 'EvaluationForm') or (d.biddingCode = s.refId and s.refType = 'BiddingPackage' and :follow = 1)) " +
            "where " +
            "d.companyId = :companyId " +
            "and d.status = 1 " +
            "and (((lower(d.name) like concat ('%', lower(:letter), '%') or COALESCE(:letter, '#') = '#')) " +
            "or ((lower(d.code) like concat ('%', lower(:letter), '%') or COALESCE(:letter, '#') = '#'))) " +
            "and (d.createDate BETWEEN :start AND :end) " +
            "and (d.biddingCode IN (:biddingCode) OR COALESCE(:biddingCode, '#') = '#') " +
            "and (d.createBy IN (:users) OR COALESCE(:users, '#') = '#' ) " +
            "and (d.state IN (:state) OR COALESCE(:state, '#') = '#' ) " +
            "  and ((s.grantType = 'User' and s.grantId in (:userIds)) " +
            "      or (s.grantType = 'Group' and s.grantId in (:groups)) " +
            "      or (s.grantType = 'Org' and s.grantId like concat('/', :orgId, '/')) " +
            "      or d.createBy in (:userIds) or COALESCE(:full, 0) = 1) " +
            "order by d.createDate desc " +
            "")
    Page filter(@Param("companyId") Long companyId,
                @Param("letter") String letter,
                @Param("start") Instant start,
                @Param("end") Instant end,
                @Param("biddingName") Set<String> biddingCode,
                @Param("users") Set<String> users,
                @Param("state") Set<String> state,
                @Param("full") Integer full,
                @Param("userIds") List<String> userIds,
                @Param("groups") List<String> groups,
                @Param("follow") int follow,
                @Param("orgId") String orgId,
                Pageable pageable);

    Optional<EvaluationForm> findByCompanyIdAndBiddingCodeAndStatus(Long companyId, String biddingCode, int status);

    boolean existsByBiddingCode(String biddingCode);

    @Query(value = "select bp.currencyCode as currencyCode " +
            "from EvaluationForm ef join BiddingPackage bp " +
            "on ef.biddingCode = bp.code " +
            "where ef.companyId = :companyId " +
            "and ef.status  = 1 " +
            "and bp.status = 1 " +
            "and ef.id = :id ")
    Optional<BiddingFormInterface> findInfoByBiddingPackage(
            @Param("companyId") Long companyId,
            @Param("id") String id);

    List<EvaluationForm> findByCompanyIdAndBiddingCode(Long companyId, String biddingPackageCode);
}
