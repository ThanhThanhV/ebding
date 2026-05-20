package com.xdp.repository;

import com.xdp.lib.repo.BaseRepo;
import com.xdp.model.BiddingDecisionNote;
import com.xdp.model.Quotation;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

@Repository
public interface QuotationRepository extends BaseRepo<Quotation, Long> {


   Quotation findByIdAndCompanyId(Long id, Long companyId);


   @Query(value = "select br " +
           "from Quotation as br " +
           "where br.companyId = :companyId " +
           "  and br.vendorCode = :vendorCode " +
           "  and ((lower(br.quotationCode) like concat('%', lower(:query), '%') or COALESCE(:query, '#') = '#') " +
           "    ) " +
           "  and (br.state in (:state) or COALESCE(:state, '#') = '#') " +
           "order by br.createDate desc")
   Page<Quotation> filter(@Param("companyId") Long companyId,
                                    @Param("query") String query,
                                    @Param("state") List<String> state,
                                    @Param("vendorCode") String vendorCode,
                                    Pageable pageable);
   List<Quotation> findAllByStateInAndDateValidQuotationBefore(List<String> state, Instant now);

   List<Quotation> findByQuotationCodeAndCompanyId(String quotation, Long cid);
}
