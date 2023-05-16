package com.xdp.repository;

import com.xdp.lib.repo.BaseRepo;
import com.xdp.model.EvaluationType;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface EvaluationTypeRepository extends BaseRepo<EvaluationType, String> {
    Optional<EvaluationType> findByCompanyIdAndEvaluationFormIdAndEvaluationIdAndStatus
            (Long companyId, String evaluationFormId, String evaluationId, int status);
    boolean existsByCompanyIdAndEvaluationFormIdAndEvaluationIdAndStatus
            (Long companyId, String evaluationFormId, String evaluationId, int status);
    List<EvaluationType> findByCompanyIdAndEvaluationFormIdAndStatusAndIsForBidding
            (Long companyId, String evaluationFormId, int status, boolean isForBidding);
    List<EvaluationType> findByCompanyIdAndEvaluationFormIdAndStatus
            (Long companyId, String evaluationFormId, int status);
    Optional<EvaluationType> findByCompanyIdAndIdAndStatus(Long companyId, String id, int status);

    List<EvaluationType> findByCompanyIdAndEvaluationFormIdAndEvaluationCodeInAndStatusAndIsForBidding
            (Long companyId, String evaluationFormId, List<String> evaluationCode, int status, boolean isForBidding);
}
