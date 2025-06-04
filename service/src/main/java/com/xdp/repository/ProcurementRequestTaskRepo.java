package com.xdp.repository;

import com.xdp.lib.repo.BaseRepo;
import com.xdp.model.ProcurementRequestTask;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProcurementRequestTaskRepo extends BaseRepo<ProcurementRequestTask, Long> {

    ProcurementRequestTask findByProcurementRequestIdAndCompanyId(Long pid, Long cid);
    List<ProcurementRequestTask> findByProcurementRequestIdInAndCompanyId(List<Long> pid, Long cid);
}
