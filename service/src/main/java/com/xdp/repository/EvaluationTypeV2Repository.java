package com.xdp.repository;

import com.xdp.lib.repo.BaseRepo;
import com.xdp.model.EvaluationTypeV2;

import java.util.List;

public interface EvaluationTypeV2Repository extends BaseRepo<EvaluationTypeV2, String> {
    List<EvaluationTypeV2> findByCompanyIdAndEvaluationFormV2Id(Long cid, String evaluationFormId);
}
