package com.xdp.repository;

import com.xdp.lib.repo.BaseRepo;
import com.xdp.model.Quotation;
import com.xdp.model.QuotationItem;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.List;

public interface QuotationItemRepository extends BaseRepo<QuotationItem, Long> {
    @Query(value="select distinct qi " +
            "from QuotationItem qi join Quotation q " +
            "on qi.quotationCode = q.quotationCode " +
            "  and q.companyId = :companyId " +
            "  and (q.vendorCode in (:vendorCode) or COALESCE(:vendorCode, '#') = '#') " +
            "  and (qi.state in (:state) or COALESCE(:state, '#') = '#') " +
            "  and (qi.itemId in (:itemId) or COALESCE(:itemId, '#') = '#') " +
            "  and (qi.currencyId in (:currencyId) or COALESCE(:currencyId, '#') = '#') " +
            "  and (:fromEmpty = 1 or qi.createDate >= :from) " +
            "  and (:toEmpty = 1 or qi.createDate <= :to) " +
            "  and ((lower(qi.quotationCode)) like concat('%', lower(:query), '%') or COALESCE(:query, '#') = '#') " +
            "ORDER BY qi.createDate ")
    List<QuotationItem> itemFilter(@Param("state") List<String> state,
                                   @Param("vendorCode") List<String> vendorCode,
                                   @Param("itemId") List<Long> itemId,
                                   @Param("currencyId") List<String> currencyId,
                                   @Param("from") Instant from,
                                   @Param("fromEmpty") Integer fromEmpty,
                                   @Param("to") Instant to,
                                   @Param("toEmpty") Integer toEmpty,
                                   @Param("companyId") Long companyId,
                                   @Param("query") String query,
                                   Pageable pageable);


    List<QuotationItem> findAllByQuotationCodeAndCompanyId(String quotationCode, Long companyId);
    /** Toàn bộ dòng chào hàng của công ty — dùng chuyển id hàng sang danh mục MD mới (ItemCatalogMigrationService). */
    List<QuotationItem> findAllByCompanyId(Long companyId);
    List<QuotationItem> findAllByQuotationCodeInAndStateIn(List<String> quotationCode, List<String> state);

}
