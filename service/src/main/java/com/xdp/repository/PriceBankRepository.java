package com.xdp.repository;

import com.xdp.model.PriceBank;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Date;
import java.util.List;

@Repository
public interface PriceBankRepository extends JpaRepository<PriceBank, Long> {

    @Query("SELECT p FROM PriceBank p WHERE " +
            "p.companyId = :companyId AND " +
            "p.status = 1 AND " +
            "(:priceSources IS NULL OR p.priceSource IN :priceSources) AND " +
            "(:vendorIds IS NULL OR p.vendorId IN :vendorIds) AND " +
            "(:itemIds IS NULL OR p.itemId IN :itemIds) AND " +
            "(:currencyIds IS NULL OR p.currencyId IN :currencyIds) AND " +
            "(CAST(:fromDate AS date) IS NULL OR CAST(p.effectiveDate AS date) >= :fromDate) AND " +
            "(CAST(:toDate AS date) IS NULL OR CAST(p.effectiveDate AS date) <= :toDate)")
    Page<PriceBank> search(
            @Param("companyId") Long companyId,
            @Param("priceSources") List<Integer> priceSources,
            @Param("vendorIds") List<String> vendorIds,
            @Param("itemIds") List<Long> itemIds,
            @Param("currencyIds") List<String> currencyIds,
            @Param("fromDate") Date fromDate,
            @Param("toDate") Date toDate,
            Pageable pageable);

    List<PriceBank> findByItemIdAndStatusAndCompanyIdOrderByEffectiveDateDesc(
            Long itemId, int status, Long companyId);

    List<PriceBank> findByVendorIdAndItemIdAndStatusAndCompanyIdOrderByEffectiveDateDesc(
            String vendorId, Long itemId, int status, Long companyId);
}