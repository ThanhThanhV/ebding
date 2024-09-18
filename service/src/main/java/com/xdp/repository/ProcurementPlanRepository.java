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
            "WHERE (p.status in (:status) or COALESCE(:status, '#') = '#') " +
            "AND (p.departmentId in (:departmentId) or COALESCE(:departmentId, '#') = '#') " +
            "AND (p.fundingSourceId in (:fundingSourceId) or COALESCE(:fundingSourceId, '#') = '#') " +
            "AND (:year IS NULL OR p.year = :year) " +
            "AND p.companyId = :companyId " +
            "AND (COALESCE(:planCode, '') = '' OR p.planCode LIKE %:planCode%) "
    )
    Page<ProcurementPlan> customFilter(
            @Param("status") List<Integer> status,
            @Param("departmentId") List<Long> departmentId,
            @Param("fundingSourceId") List<Long> fundingSourceId,
            @Param("year") Integer year,
            @Param("companyId") Long companyId,
            @Param("planCode") String planCode,
            Pageable pageable);

}
