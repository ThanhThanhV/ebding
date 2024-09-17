package com.xdp.repository;

import com.xdp.lib.repo.BaseRepo;
import com.xdp.model.ProcurementPlan;
import org.apache.ibatis.annotations.Param;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.Date;
import java.util.Optional;

@Repository
public interface ProcurementPlanRepository extends BaseRepo<ProcurementPlan, Long>, JpaSpecificationExecutor<ProcurementPlan> {

    Optional<ProcurementPlan> findByIdAndCompanyId(Long id, Long companyId);

    boolean existsByPlanCodeAndCompanyId(String planCode, Long cid);

    @Query(value = "SELECT DISTINCT p " +
            "FROM ProcurementPlan p " +
            "WHERE p.status = :status " +
            "AND p.fundingSourceId  =:fundingSourceId " +
            "AND p.year = :year")
    Page<ProcurementPlan> filter(
            @Param("status") Integer status,
            @Param("fundingSourceId") String fundingSourceId,
            @Param("year") Date year,
            Pageable pageable);
}
