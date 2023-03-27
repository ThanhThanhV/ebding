package com.xdp.repository;

import com.xdp.lib.repo.BaseRepo;
import com.xdp.model.EvaluationDocumentDetail;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.Set;

@Repository
public interface EvaluationDocumentDetailRepository extends BaseRepo<EvaluationDocumentDetail, String> {
    Optional<EvaluationDocumentDetail> findByCompanyIdAndIdAndStatus(Long companyId, String id, Integer status);

    Boolean existsByEvaluationDocumentIdAndStatus(String evaluationDocumentId, Integer status);
    List<EvaluationDocumentDetail> findByEvaluationDocumentIdAndStatus(String evaluationDocumentId, Integer status);
    List<EvaluationDocumentDetail> findByEvaluationDocumentIdInAndStatus(Set<String> evaluationDocumentId, Integer status);
    List<EvaluationDocumentDetail> findByEvaluationDocumentIdInAndVendorCodeAndStatus(Set<String> evaluationDocumentId, String vendorCode, Integer status);
}
