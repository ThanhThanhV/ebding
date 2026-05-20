package com.xdp.repository;

import com.xdp.lib.repo.BaseRepo;
import com.xdp.model.BiddingCost;
import com.xdp.model.CostEstimating;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;
import java.util.Optional;


@Repository
public interface CostEstimatingRepository extends BaseRepo<CostEstimating, Long> {
    CostEstimating findByCompanyIdAndIdAndStatus(Long companyId, Long id, Integer status);
    CostEstimating findByCompanyIdAndBiddingPackageIdAndStatus(Long companyId, String id, Integer status);

    Optional<CostEstimating> findByCompanyIdAndStatusAndProcessInstanceId(Long companyId, Integer status, Long processInstanceId);

    List<CostEstimating> findByCompanyIdAndStatus(Long companyId, Integer status);

    CostEstimating findByCompanyIdAndCode(Long companyId, String code);

    //search
    @Query(value = "select ce " +
            " from CostEstimating ce " +
            " where ce.companyId = :companyId " +
            " and ( ce.status = :status or (coalesce(:status, -1) = -1) ) " +
            " and ( ce.ceState in (:state) or (coalesce(:state, '#') = '#') ) " +
            " and ( ce.orgEstimateUserId in (:orgId) or (-1 in (:orgId) ) ) " +
            " and ( ce.biddingPackageId in (:biddingPackageId) or (coalesce(:biddingPackageId, '#') = '#') ) " +
            " and ( ce.estimateDate >= :fromDate or (coalesce(:fromDate, ce.estimateDate) = ce.estimateDate) ) " +
            " and ( ce.estimateDate <= :toDate or (coalesce(:toDate, ce.estimateDate) = ce.estimateDate) ) " +
            " and (lower(concat(coalesce(ce.code, ''), coalesce(ce.name, '')) )" +
            " like (concat('%', :search, '%')) " +
            " or coalesce(:search, '#') = '#') " )
    Page<CostEstimating> search(@Param("companyId") Long companyId
            , @Param("search") String search
            , @Param("status") Integer status,
            @Param("state") List<String> state,
            @Param("orgId") List<Long> orgId,
            @Param("biddingPackageId") List<String> biddingPackageId,
            @Param("fromDate") Instant fromDate,
            @Param("toDate") Instant toDate,
            Pageable pageable );
}

