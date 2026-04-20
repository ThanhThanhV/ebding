package com.xdp.repository;

import com.xdp.lib.repo.BaseRepo;
import com.xdp.model.SupplierQuotationItem;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SupplierQuotationItemRepository extends BaseRepo<SupplierQuotationItem, Long> {

    List<SupplierQuotationItem> findAllByQuotationCodeAndCompanyId(String quotationCode, Long companyId);
}
