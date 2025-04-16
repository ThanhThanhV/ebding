package com.xdp.repository;

import com.xdp.lib.repo.BaseRepo;
import com.xdp.model.EvaluationVendorProcess;
import com.xdp.utils.enums.EvaluationType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface EvaluationVendorProcessRepo extends BaseRepo<EvaluationVendorProcess, Long> {

    @Query(value = "select pr from EvaluationVendorProcess as pr \n" +
            "where pr.companyId = :companyId \n" +
            "and (\n" +
            "  (lower(pr.code) like concat('%', lower(:filter), '%') or COALESCE(:filter, '#') = '#') \n" +
            "  or \n" +
            "  (lower(pr.name) like concat('%', lower(:filter), '%') or COALESCE(:filter, '#') = '#')\n" +
            ") \n" +
            " and (:status IS NULL OR pr.status IN :status) " +
            " and (:evaluationTypes IS NULL OR pr.evaluationType IN :evaluationTypes) " +
            "order by pr.createDate desc\n")
    Page<EvaluationVendorProcess> search(@Param("companyId") Long companyId,
                                         @Param("filter") String filter,
                                         @Param("status") List<Integer> status,
                                         @Param("evaluationTypes") List<EvaluationType> evaluationTypes,
                                         Pageable pageable);
}
