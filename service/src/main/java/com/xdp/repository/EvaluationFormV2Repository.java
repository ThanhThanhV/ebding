package com.xdp.repository;

import com.xdp.lib.repo.BaseRepo;
import com.xdp.model.EvaluationFormV2;
import com.xdp.utils.enums.EvaluationCriteriaType;

import java.util.List;
import java.util.Optional;

public interface EvaluationFormV2Repository extends BaseRepo<EvaluationFormV2, String> {
    Optional<EvaluationFormV2> findByCompanyIdAndId(Long cid, String id);
    List<EvaluationFormV2> findByCompanyIdAndRefId(Long cid, Long refId);
    Optional<EvaluationFormV2> findByCompanyIdAndRefIdAndEvaluationCriteriaType(Long companyId, Long refId, EvaluationCriteriaType evaluationCriteriaType);

}
