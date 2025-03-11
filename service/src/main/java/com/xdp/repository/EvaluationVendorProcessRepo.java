package com.xdp.repository;

import com.xdp.lib.repo.BaseRepo;
import com.xdp.model.EvaluationVendorProcess;
import com.xdp.model.RequestForQuotation;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface EvaluationVendorProcessRepo extends BaseRepo<EvaluationVendorProcess, Long> {

    @Query(value = "select pr " +
            "from EvaluationVendorProcess as pr " +
            "where pr.companyId = :companyId " +
            "  and (" +
            "  (lower(pr.code) like concat('%', lower(:query), '%') or COALESCE(:query, '#') = '#') " +
            "  or (lower(pr.name) like concat('%', lower(:query), '%') or COALESCE(:query, '#') = '#') " +
            "  ) " +
            "order by pr.createDate desc ")
    Page<EvaluationVendorProcess> search(
            @Param("companyId") Long companyId,
            @Param("query") String query,
            Pageable pageable);

}
