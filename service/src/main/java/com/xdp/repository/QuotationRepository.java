package com.xdp.repository;

import com.xdp.lib.repo.BaseRepo;
import com.xdp.model.Quotation;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface QuotationRepository extends BaseRepo<Quotation, Long> {

    @Query(value="select distinct q " +
            "from Quotation q " +
            "where q.companyId = :companyId " +
            "  and (q.vendorId = (:vendorId) or COALESCE(:vendorId, '#') = '#') ")
    Page<Quotation> filter(@Param("vendorId") String vendorId,
                           @Param("companyId") Long companyId,
                           Pageable pageable);

   Quotation findByIdAndCompanyId(Long id, Long companyId);
}
