package com.xdp.repository;

import com.xdp.lib.repo.BaseRepo;
import com.xdp.model.InvoiceItem;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface InvoiceItemRepository extends BaseRepo<InvoiceItem, Long> {
    List<InvoiceItem> findAllByInvoiceId(Long invoiceId);
}
