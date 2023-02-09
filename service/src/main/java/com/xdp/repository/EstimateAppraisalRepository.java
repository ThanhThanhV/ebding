package com.xdp.repository;

import com.xdp.lib.repo.BaseRepo;
import com.xdp.model.EstimateAppraisal;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface EstimateAppraisalRepository extends BaseRepo<EstimateAppraisal, String> {
    Optional<EstimateAppraisal> findByCompanyIdAndPrNumberAndStatus(Long companyId, String prNumber, int status);
}
