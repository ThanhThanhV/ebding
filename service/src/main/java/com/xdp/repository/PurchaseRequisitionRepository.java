package com.xdp.repository;

import com.xdp.lib.repo.BaseRepo;
import com.xdp.model.PurchaseRequisition;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Date;
import java.util.List;
import java.util.Optional;

@Repository
public interface PurchaseRequisitionRepository extends BaseRepo<PurchaseRequisition, String> {
    @Query(value = "select pr " +
            "from PurchaseRequisition pr " +
            "where pr.companyId = :companyId " +
            "  and ((lower(pr.divisionRefNo) like concat('%', lower(:query), '%') or COALESCE(:query, '#') = '#') " +
            "    or (lower(pr.name) like concat('%', lower(:query), '%') or COALESCE(:query, '#') = '#') " +
            "    or (lower(pr.prNumber) like concat('%', lower(:query), '%') or COALESCE(:query, '#') = '#')) " +
            "  and (pr.priority = :priority or COALESCE(:priority, '#') = '#') " +
            "  and (pr.prType = :prType or COALESCE(:prType, '#') = '#') " +
            "  and (pr.requester = :requester or COALESCE(:requester, '#') = '#') " +
            "  and (pr.requesterUnit = :requesterUnit or COALESCE(:requesterUnit, '#') = '#') " +
            "  and (pr.state in (:state) or COALESCE(:state, '#') = '#') " +
            "  and (pr.requestDate >= :from or COALESCE(:from, '1970-01-01 17:01:14.0000000') = '1970-01-01 17:01:14.0000000') " +
            "  and (pr.requestDate <= :to or COALESCE(:to, '1970-01-01 17:01:14.0000000') = '1970-01-01 17:01:14.0000000') " +
            "order by pr.createDate desc")
    Page<PurchaseRequisition> filter(@Param("companyId") Long companyId, @Param("query") String query,
                                     @Param("priority") String priority, @Param("prType") String prType,
                                     @Param("requester") String requester, @Param("requesterUnit") String requesterUnit,
                                     @Param("state") List<String> state, @Param("from") Date from, @Param("to") Date to,
                                     Pageable pageable);

    Optional<PurchaseRequisition> findByCompanyIdAndId(Long companyId, String id);

    Optional<PurchaseRequisition> findByCompanyIdAndPrNumber(Long companyId, String prNumber);

    Boolean existsByCompanyIdAndPrNumber(Long companyId, String prNumber);
}