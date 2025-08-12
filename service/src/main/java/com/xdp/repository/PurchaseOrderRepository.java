package com.xdp.repository;

import com.xdp.lib.repo.BaseRepo;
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
    long countByCompanyId(Long companyId);

    Optional<PurchaseOrder> findByIdAndCompanyId(Long id, Long companyId);
    Optional<PurchaseOrder> findByPurchaseOrderCodeAndCompanyIdAndStatus(String code, Long companyId, Integer status);

    @Query(value = "select pr from PurchaseOrder as pr \n" +
            "where pr.companyId = :companyId \n" +
            "and (\n" +
            "  (lower(pr.purchaseOrderCode) like concat('%', lower(:filter), '%') or COALESCE(:filter, '#') = '#') \n" +
            "  or \n" +
            "  (lower(pr.purchaseOrderName) like concat('%', lower(:filter), '%') or COALESCE(:filter, '#') = '#')\n" +
            ") \n" +
            "order by pr.createDate desc\n")
    Page<PurchaseOrder> search(@Param("companyId") Long companyId,
                                 @Param("filter") String filter,
                                 Pageable pageable);

    @Query("select count(id) from PurchaseOrder where companyId = :companyId and status is not null")
    long countAllByCompanyId(Long companyId);

    Optional<PurchaseOrder> findByCompanyIdAndStatusAndProcessInstanceId(Long companyId, Integer status, Long processInstancId);

    List<PurchaseOrder> findAllByCompanyIdAndStatus(Long companId, Integer status);

    @Query("SELECT po FROM PurchaseOrder po " +
            "WHERE po.companyId = :companyId " +
            "AND po.vendorCode = :vendorCode " +
            "AND po.status = :status " +
            "ORDER BY po.createDate DESC")
    List<PurchaseOrder> findByCompanyIdAndVendorCodeAndStatus(
            @Param("companyId") Long companyId,
            @Param("vendorCode") String vendorCode,
            @Param("status") Integer status);
}
