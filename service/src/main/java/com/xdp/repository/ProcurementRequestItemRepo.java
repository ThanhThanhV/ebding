package com.xdp.repository;

import com.xdp.lib.repo.BaseRepo;
import com.xdp.model.ProcurementPlanItem;
import com.xdp.model.ProcurementRequestItem;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProcurementRequestItemRepo extends BaseRepo<ProcurementRequestItem, Long> {
    List<ProcurementRequestItem> findAllByProcurementRequestId(Long procurementRequestId);
    List<ProcurementRequestItem> findAllByCompanyIdAndProcurementRequestId(Long cid, Long procurementRequestId);

    List<ProcurementRequestItem> findByCompanyIdAndProcurementRequestIdAndStatus(Long companyId, Long procurementRequestId, Integer status);

    List<ProcurementRequestItem> findByCompanyIdAndStatusAndProcurementRequestIdIn(Long companyId, Integer status, List<Long> procurementRequestIds);
}
