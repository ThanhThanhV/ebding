package com.xdp.repository;

import com.xdp.lib.repo.BaseRepo;
import com.xdp.model.EvaluationCriteriaV2;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface EvaluationCriteriaV2Repository extends BaseRepo<EvaluationCriteriaV2, String> {

    List<EvaluationCriteriaV2> findByCompanyIdAndEvaluationTypeV2IdIn(Long companyId, List<String> evaluationTypeIds);

    @Modifying
    @Query("delete from EvaluationCriteriaV2 e where e.companyId =:cid and e.evaluationTypeV2Id = :typeId")
    void deleteAllByCompanyIdAndEvaluationTypeV2Id(@Param("cid") Long companyId,@Param("typeId") String evaluationTypeV2Id);


}
