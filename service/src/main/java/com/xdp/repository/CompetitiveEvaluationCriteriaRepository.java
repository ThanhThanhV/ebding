package com.xdp.repository;

import com.xdp.lib.repo.BaseRepo;
import com.xdp.model.CompetitiveEvaluationCriteria;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CompetitiveEvaluationCriteriaRepository extends BaseRepo<CompetitiveEvaluationCriteria, Long> {
    List<CompetitiveEvaluationCriteria> findAllByEvaluationIdAndCompanyId(Long evaluationId, Long companyId);
    void deleteAllByEvaluationIdAndCompanyId(Long evaluationId, Long companyId);
}
