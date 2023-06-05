package com.xdp.repository;

import com.xdp.dto.BiddingFormInterface;
import com.xdp.lib.repo.BaseRepo;
import com.xdp.model.EvaluationForm;
import org.apache.ibatis.annotations.Param;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.Date;
import java.util.Optional;
import java.util.Set;

@Repository
public interface EvaluationFormRepository extends BaseRepo<EvaluationForm, String> {
    boolean existsByCompanyIdAndBiddingCodeAndStatusAndStateNot(Long companyId, String biddingCode, int status, String state);

    Optional<EvaluationForm> findByCompanyIdAndIdAndStatus(Long companyId, String id, int status);

    @Query(value = "SELECT d " +
            "from EvaluationForm d " +
            "where " +
            "d.companyId = :companyId " +
            "and d.status = 1 " +
            "and (((lower(d.name) like concat ('%', lower(:letter), '%') or COALESCE(:letter, '#') = '#')) " +
                "or ((lower(d.code) like concat ('%', lower(:letter), '%') or COALESCE(:letter, '#') = '#'))) " +
            "and (d.createDate BETWEEN :start AND :end) " +
            "and (d.biddingCode IN (:biddingCode) OR COALESCE(:biddingCode, '#') = '#') " +
            "and (d.createBy IN (:users) OR COALESCE(:users, '#') = '#' ) " +
            "and (d.state IN (:state) OR COALESCE(:state, '#') = '#' ) " +
            "order by d.createDate desc " +
            "")
    Page filter(@Param("companyId") Long companyId,@Param("letter") String letter, @Param("start") Date start,
                @Param("end") Date end, @Param("biddingName") Set<String> biddingCode,
                @Param("users") Set<String> users, @Param("state") Set<String> state, Pageable pageable);

    Optional<EvaluationForm> findByCompanyIdAndBiddingCodeAndStatus(Long companyId, String biddingCode, int status);

    boolean existsByBiddingCode(String biddingCode);

    @Query(value = "select bp.currencyCode as currencyCode " +
            "from EvaluationForm ef join BiddingPackage bp " +
            "on ef.biddingCode = bp.code " +
            "where ef.companyId = :companyId " +
            "and ef.status  = 1 " +
            "and bp.status = 1 " +
            "and ef.id = :id ")
    Optional<BiddingFormInterface> findInfoByBiddingPackage(@Param("companyId") Long companyId, @Param("id") String id);
}
