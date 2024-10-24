package com.xdp.repository;

import com.xdp.lib.repo.BaseRepo;
import com.xdp.model.EvaluationCriteria;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface EvaluationCriteriaRepository extends BaseRepo<EvaluationCriteria, String> {
    List<EvaluationCriteria> findByCompanyIdAndEvaluationTypeIdAndStatus(Long companyId, String evaluationTypeId, int status);

    @Query(value = "select eva " +
            "from EvaluationCriteria eva " +
            "where eva.companyId = :companyId " +
            "and eva.evaluationTypeId in (:evaluationTypeId) " +
            "and eva.status = 1")
    Page<EvaluationCriteria> filter(@Param("companyId") Long companyId,
                                    @Param("evaluationTypeId") List<String> evaluationTypeId,
                                    Pageable pageable);

    @Modifying
    void deleteByCompanyIdAndEvaluationTypeIdAndEvaluationId(Long companyId, String evaluationTypeId, String evaluationId);

    List<EvaluationCriteria> findByCompanyIdAndEvaluationTypeId(Long companyId, String evaluationTypeId);

    List<EvaluationCriteria> findByCompanyIdAndEvaluationId(Long companyId, String evaluationId);

}
