package com.xdp.repository;

import com.xdp.lib.repo.BaseRepo;
import com.xdp.model.ProcurementPlan;
import com.xdp.model.ProcurementRequest;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProcurementRequestRepo extends BaseRepo<ProcurementRequest, Long>, JpaSpecificationExecutor<ProcurementRequest> {
    List<ProcurementRequest> findAllByCompanyIdAndStatus(Long companyId , Integer status);
}
