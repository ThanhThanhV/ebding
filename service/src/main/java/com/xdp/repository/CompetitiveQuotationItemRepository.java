package com.xdp.repository;

import com.xdp.lib.repo.BaseRepo;
import com.xdp.model.CompetitiveQuotationItem;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CompetitiveQuotationItemRepository extends BaseRepo<CompetitiveQuotationItem, Long> {

    List<CompetitiveQuotationItem> findAllByQuotationCodeAndCompanyId(String quotationCode, Long companyId);
}
