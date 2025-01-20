package com.xdp.repository;

import com.xdp.lib.repo.BaseRepo;
import com.xdp.model.BudgetSyncData;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface BudgetSyncDataRepository extends BaseRepo<BudgetSyncData, Long> {

    public List<BudgetSyncData> findAllByIsProcessed(Boolean isProcess);

}
