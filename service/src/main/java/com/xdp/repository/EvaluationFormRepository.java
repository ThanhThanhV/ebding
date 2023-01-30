package com.xdp.repository;

import com.xdp.lib.repo.BaseRepo;
import com.xdp.model.EvaluationForm;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface EvaluationFormRepository extends BaseRepo<EvaluationForm, String> {
    boolean existByCompanyIdAndBiddingCodeAndStatus(Long companyId, String biddingCode, int status);
    Optional<EvaluationForm> findByCompanyIdAndIdAndStatus(Long companyId, String id, int status);
}
