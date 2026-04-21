package com.xdp.repository;

import com.xdp.lib.repo.BaseRepo;
import com.xdp.model.CompetitiveEvaluationItem;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CompetitiveEvaluationItemRepository extends BaseRepo<CompetitiveEvaluationItem, Long> {
    List<CompetitiveEvaluationItem> findAllByEvaluationIdAndCompanyId(Long evaluationId, Long companyId);
    void deleteAllByEvaluationIdAndCompanyId(Long evaluationId, Long companyId);
}
