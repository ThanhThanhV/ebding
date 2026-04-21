package com.xdp.repository;

import com.xdp.lib.repo.BaseRepo;
import com.xdp.model.CompetitiveEvaluationResult;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CompetitiveEvaluationResultRepository extends BaseRepo<CompetitiveEvaluationResult, Long> {
    List<CompetitiveEvaluationResult> findAllByEvaluationIdAndCompanyId(Long evaluationId, Long companyId);
    void deleteAllByEvaluationIdAndCompanyId(Long evaluationId, Long companyId);
}
