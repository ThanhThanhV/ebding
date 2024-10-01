package com.xdp.repository;

import com.xdp.lib.repo.BaseRepo;
import com.xdp.model.CostEstimating;
import com.xdp.model.CostEstimatingDetail;
import org.springframework.stereotype.Repository;

import java.util.List;


@Repository
public interface CostEstimatingDetailRepository extends BaseRepo<CostEstimatingDetail, Long> {
    List<CostEstimatingDetail> findByCompanyIdAndCostEstimatingIdAndStatus(Long companyId, Long costEstimatingId, Integer status);
    List<CostEstimatingDetail> findByCompanyIdAndIdInAndStatus(Long companyId, List<Long> ids, Integer status);

    List<CostEstimatingDetail> findByCompanyIdAndCostEstimatingIdInAndStatus(Long companyId, List<Long> costEstimatingIds, Integer status);

    List<CostEstimatingDetail> findAllByCosAndCostEstimatingId(Long id);
}

