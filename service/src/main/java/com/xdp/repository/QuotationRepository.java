package com.xdp.repository;

import com.xdp.lib.repo.BaseRepo;
import com.xdp.model.Quotation;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface QuotationRepository extends BaseRepo<Quotation, Long> {

    List<Quotation> findAllByVendorIdAndCompanyId(String vendorId, Long companyId);

   Quotation findByIdAndCompanyId(Long id, Long companyId);
}
