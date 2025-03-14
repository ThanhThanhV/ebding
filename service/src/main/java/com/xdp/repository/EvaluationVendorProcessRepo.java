package com.xdp.repository;

import com.xdp.lib.repo.BaseRepo;
import com.xdp.model.EvaluationVendorProcess;
import com.xdp.model.PurchaseOrder;
import com.xdp.model.RequestForQuotation;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface EvaluationVendorProcessRepo extends BaseRepo<EvaluationVendorProcess, Long> {

//    @Query(value = "select pr " +
//            "from EvaluationVendorProcess as pr " +
//            "where pr.companyId = :companyId " +
//            "  and (" +
//            "  (lower(pr.code) like concat('%', lower(:query), '%') or COALESCE(:query, '#') = '#') " +
//            "  or (lower(pr.name) like concat('%', lower(:query), '%') or COALESCE(:query, '#') = '#') " +
//            "  ) " +
//            "order by pr.createDate desc ")
//    Page<EvaluationVendorProcess> search(
//            @Param("companyId") Long companyId,
//            @Param("query") String query,
//            Pageable pageable);

    @Query(value = "select pr from EvaluationVendorProcess as pr \n" +
            "where pr.companyId = :companyId \n" +
            "and (\n" +
            "  (lower(pr.code) like concat('%', lower(:filter), '%') or COALESCE(:filter, '#') = '#') \n" +
            "  or \n" +
            "  (lower(pr.name) like concat('%', lower(:filter), '%') or COALESCE(:filter, '#') = '#')\n" +
            ") \n" +
            " and (:state IS NULL OR pr.state IN :state) " +
            " and (:vendorEvaluationId IS NULL OR pr.vendorEvaluationId IN :vendorEvaluationId) " +
            "order by pr.createDate desc\n")
    Page<EvaluationVendorProcess> search(@Param("companyId") Long companyId,
                                         @Param("filter") String filter,
                                         @Param("state") List<Integer> state,
                                         @Param("vendorEvaluationId") List<Long> vendorEvaluationId,
                                         Pageable pageable);
}
