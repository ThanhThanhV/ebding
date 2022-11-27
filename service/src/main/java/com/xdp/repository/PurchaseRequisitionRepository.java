package com.xdp.repository;

import com.xdp.lib.repo.BaseRepo;
import com.xdp.model.PurchaseRequisition;
import org.springframework.stereotype.Repository;

@Repository
public interface PurchaseRequisitionRepository extends BaseRepo<PurchaseRequisition, String> {
}