package com.xdp.repository;

import com.xdp.lib.repo.BaseRepo;
import com.xdp.model.ProcurementPlan;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

@Repository
public interface ProcurementPlanRepository extends BaseRepo<ProcurementPlan, String>, JpaSpecificationExecutor<ProcurementPlan> {
}
