package com.xdp.repository;

import com.xdp.lib.repo.BaseRepo;
import com.xdp.model.ProcurementPlan;
import com.xdp.model.PurchaseOrder;
import org.apache.ibatis.annotations.Param;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PurchaseOrderRepository extends BaseRepo<PurchaseOrder, Long> {
    boolean existsByPurchaseOrderCodeAndCompanyId(String purchaseOrderCode, Long companyId);

    Optional<PurchaseOrder> findByIdAndCompanyId(Long id, Long companyId);

    @Query(value = "select pr " +
            "from ProcurementPlan as pr " +
            "where pr.companyId = :companyId " +
            "  and (" +
            "  (lower(pr.planCode) like concat('%', lower(:filter), '%') or COALESCE(:filter, '#') = '#') " +
            "  or (lower(pr.planName) like concat('%', lower(:filter), '%') or COALESCE(:filter, '#') = '#') " +
            "  ) " +
            " order by pr.createDate desc")
    Page<PurchaseOrder> search(@Param("companyId") Long companyId,
                                 @Param("filter") String filter,
                                 Pageable pageable);

    Optional<PurchaseOrder> findByCompanyIdAndStatusAndProcessInstanceId(Long companyId, Integer status, Long processInstancId);

    List<PurchaseOrder> findAllByCompanyIdAndStatus(Long companId, Integer status);
}
