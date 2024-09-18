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

import java.util.Date;
import java.util.List;


@Repository
public interface CostEstimatingRepository extends BaseRepo<CostEstimating, Long> {
    CostEstimating findByCompanyIdAndIdAndStatus(Long companyId, Long id, Integer status);

    List<CostEstimating> findByCompanyIdAndStatus(Long companyId, Integer status);

    //search
    @Query(value = "select ce " +
            " from CostEstimating ce " +
            " where ce.companyId = :companyId " +
            " and ( ce.status = :status or (coalesce(:status, -1) = -1) ) " +
            " and ( ce.state = :state or (coalesce(:state, ce.state) = ce.state) ) " +
            " and ( ce.orgEstimateUserId = :orgId or (coalesce(:orgId, ce.orgEstimateUserId) = ce.orgEstimateUserId) ) " +
            " and ( ce.biddingPackageId = :biddingPackageId or (coalesce(:biddingPackageId, ce.biddingPackageId) = ce.biddingPackageId) ) " +
            " and ( ce.estimateDate >= :fromDate or (coalesce(:fromDate, ce.estimateDate) = ce.estimateDate) ) " +
            " and ( ce.estimateDate <= :toDate or (coalesce(:toDate, ce.estimateDate) = ce.estimateDate) ) " +
            " and (lower(concat(coalesce(ce.code, ''), coalesce(ce.name, '')) )" +
            " like (concat('%', :search, '%')) " +
            " or coalesce(:search, '#') = '#') " )
    Page<CostEstimating> search(@Param("companyId") Long companyId
            , @Param("search") String search
            , @Param("status") Integer status,
            @Param("state") String state,
            @Param("orgId") Long orgId,
            @Param("biddingPackageId") Long biddingPackageId,
            @Param("fromDate") Date fromDate,
            @Param("toDate") Date toDate,
            Pageable pageable );
}

