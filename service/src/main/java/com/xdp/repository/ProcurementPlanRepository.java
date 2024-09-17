package com.xdp.repository;

import com.xdp.lib.repo.BaseRepo;
import com.xdp.model.ProcurementPlan;
import org.apache.ibatis.annotations.Param;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ProcurementPlanRepository extends BaseRepo<ProcurementPlan, Long>, JpaSpecificationExecutor<ProcurementPlan> {

    Optional<ProcurementPlan> findByIdAndCompanyId(Long id, Long companyId);

    boolean existsByPlanCodeAndCompanyId(String planCode, Long cid);

//    @Query(value = "SELECT p FROM ProcurementPlan p WHERE " +
//            "(p.planCode LIKE %:planCode%) " +
//            "and (p.planName LIKE %:planName%) " +
//            "and (p.year LIKE %:year%) " +
//            "and (p.fundingSourceId LIKE %:fundingSourceId%) " +
//            "and (p.responsibleUnitId LIKE %:responsibleUnitId%) "
//    )
//    Page<ProcurementPlan> customFilter(
//            @Param("planCode") String planCode,
//            @Param("planName") String planName,
//            @Param("year") String year,
////            @Param("estimatedAmountMin") BigDecimal estimatedAmountMin,
////            @Param("estimatedAmountMax") BigDecimal estimatedAmountMax,
//            @Param("fundingSourceId") String fundingSourceId,
//            @Param("responsibleUnitId") String responsibleUnitId,
////            @Param("createDateStart") Date createDateStart,
////            @Param("createDateEnd") Date createDateEnd,
////            @Param("updateDateStart") Date updateDateStart,
////            @Param("updateDateEnd") Date updateDateEnd,
////            @Param("status") Integer status,
//            Pageable pageable);
}
