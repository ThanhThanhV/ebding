package com.xdp.repository;

import com.xdp.lib.repo.BaseRepo;
import com.xdp.model.QuotationItem;

import java.util.List;

public interface QuotationItemRepository extends BaseRepo<QuotationItem, Long> {
    List<QuotationItem> findAllByQuotationIdAndCompanyId(Long quotationId, Long companyId);
}
