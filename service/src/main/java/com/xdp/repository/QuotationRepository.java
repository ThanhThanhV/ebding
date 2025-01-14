package com.xdp.repository;

import com.xdp.command.QuotationSearchDto;
import com.xdp.lib.repo.BaseRepo;
import com.xdp.model.Quotation;
import com.xdp.model.QuotationItem;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Date;
import java.util.List;
import java.util.Optional;

@Repository
public interface QuotationRepository extends BaseRepo<Quotation, Long> {


   Quotation findByIdAndCompanyId(Long id, Long companyId);

   Page<Quotation> findAllByCompanyIdAndVendorCode(Long cid, String vendorCode, Pageable pageable);
}
