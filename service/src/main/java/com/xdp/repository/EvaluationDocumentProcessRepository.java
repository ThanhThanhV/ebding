package com.xdp.repository;

import com.xdp.lib.repo.BaseRepo;
import com.xdp.model.EvaluationDocumentProcess;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface EvaluationDocumentProcessRepository extends BaseRepo<EvaluationDocumentProcess, Long> {

    Optional<EvaluationDocumentProcess> findByCompanyIdAndStatusAndProcessInstanceId(Long cid, Integer status, Long pid);

    Optional<EvaluationDocumentProcess> findByCompanyIdAndEvaluationIdAndEvaluationType(Long cid, String evaluationId, String evaluationType);

    List<EvaluationDocumentProcess> findAllByEvaluationId(String evaluationId);
}
