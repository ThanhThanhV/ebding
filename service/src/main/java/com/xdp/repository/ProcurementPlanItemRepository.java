package com.xdp.repository;

import com.xdp.lib.repo.BaseRepo;
import com.xdp.model.History;
import com.xdp.model.ProcurementPlanItem;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProcurementPlanItemRepository extends BaseRepo<ProcurementPlanItem, Long> {

    List<ProcurementPlanItem> findAllByProcurementPlanIdAndCompanyId(Long procurementPlanId, Long companyId);
}
