package com.xdp.repository;

import com.xdp.lib.repo.BaseRepo;
import com.xdp.model.ProcurementPlan;
import org.apache.ibatis.annotations.Param;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.Date;

@Repository
public interface ProcurementPlanRepository extends BaseRepo<ProcurementPlan, String>, JpaSpecificationExecutor<ProcurementPlan> {

    boolean existsByProcurementPlanCode(String procurementPlanCode);

    @Query(value = "SELECT p FROM ProcurementPlan p WHERE " +
            "(p.procurementPlanCode LIKE %:procurementPlanCode%) " +
            "and (p.procurementPlanName LIKE %:procurementPlanName%) " +
            "and (p.year LIKE %:year%) " +
            "and (p.fundingSourceId LIKE %:fundingSourceId%) " +
            "and (p.responsibleUnitId LIKE %:responsibleUnitId%) "
//            "and (p.status)"
    )
    Page<ProcurementPlan> customFilter(
            @Param("procurementPlanCode") String procurementPlanCode,
            @Param("procurementPlanName") String procurementPlanName,
            @Param("year") String year,
//            @Param("estimatedAmountMin") BigDecimal estimatedAmountMin,
//            @Param("estimatedAmountMax") BigDecimal estimatedAmountMax,
            @Param("fundingSourceId") String fundingSourceId,
            @Param("responsibleUnitId") String responsibleUnitId,
//            @Param("createDateStart") Date createDateStart,
//            @Param("createDateEnd") Date createDateEnd,
//            @Param("updateDateStart") Date updateDateStart,
//            @Param("updateDateEnd") Date updateDateEnd,
//            @Param("status") Integer status,
            Pageable pageable);
}
