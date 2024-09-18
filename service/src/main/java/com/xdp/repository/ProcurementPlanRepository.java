package com.xdp.repository;

import com.xdp.lib.repo.BaseRepo;
import com.xdp.model.ProcurementPlan;
import org.apache.ibatis.annotations.Param;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ProcurementPlanRepository extends BaseRepo<ProcurementPlan, Long> {

    Optional<ProcurementPlan> findByIdAndCompanyId(Long id, Long companyId);

    boolean existsByPlanCodeAndCompanyId(String planCode, Long cid);

    @Query(value = "SELECT DISTINCT p " +
            "FROM ProcurementPlan p " +
            "WHERE (:status IS NULL OR p.status IN :status) " +
            "AND (:fundingSourceId IS NULL OR p.fundingSourceId IN :fundingSourceId) " +
            "AND (:departmentId IS NULL OR p.departmentId IN :departmentId) " +
            "AND (:year IS NULL OR p.year IN :year) " +
            "AND (p.companyId = :companyId) "
    )
    Page<ProcurementPlan> customFilter(
            @Param("status") List<Integer> status,
            @Param("departmentId") List<Long> departmentId,
            @Param("fundingSourceId") List<Long> fundingSourceId,
            @Param("year") List<Integer> year,
            @Param("companyId") Long companyId,
            Pageable pageable);

}
