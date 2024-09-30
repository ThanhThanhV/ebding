package com.xdp.repository;

import com.xdp.lib.repo.BaseRepo;
import com.xdp.model.Invoice;
import com.xdp.model.ProcurementPlan;
import org.apache.ibatis.annotations.Param;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface InvoiceRepository extends BaseRepo<Invoice, Long> {
    boolean existsByInvoiceCodeAndCompanyId(String invoiceCode, Long companyId);

    @Query(value = "select pr " +
            "from Invoice as pr " +
            "where pr.companyId = :companyId " +
            "  and (" +
            "  (lower(pr.invoiceCode) like concat('%', lower(:filter), '%') or COALESCE(:filter, '#') = '#') " +
            "  ) " +
            " order by pr.createDate desc")
    Page<Invoice> search(@Param("companyId") Long companyId,
                                 @Param("filter") String filter,
                                 Pageable pageable);

    List<Invoice> findAllByCompanyId(Long companyId);

    List<Invoice> findAllByPaymentInforId(Long paymentInforId);

    List<Invoice> findAllByVendorIdAndCompanyId(String vendorId, Long companyId);
}
