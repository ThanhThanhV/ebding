package com.xdp.repository;

import com.xdp.lib.repo.BaseRepo;
import com.xdp.model.RequestForQuotationItem;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;

@Repository
public interface RequestForQuotationItemRepository extends BaseRepo<RequestForQuotationItem, String> {
    Page<RequestForQuotationItem> findByCompanyIdAndRfqNumber(Long companyId, String rfqNumber, Pageable pageable);
}
