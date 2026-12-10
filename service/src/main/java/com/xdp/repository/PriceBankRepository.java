package com.xdp.repository;

import com.xdp.model.PriceBank;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.Collection;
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
            "(coalesce(:fromDate, null) is null or p.effectiveDate >= :fromDate) " +
            " and (coalesce(:toDate, null) is null or p.effectiveDate <= :toDate) " +
            " ")
    Page<PriceBank> search(
            @Param("companyId") Long companyId,
            @Param("priceSources") List<Integer> priceSources,
            @Param("vendorIds") List<String> vendorIds,
            @Param("itemIds") List<Long> itemIds,
            @Param("currencyIds") List<String> currencyIds,
            @Param("fromDate") Instant fromDate,
            @Param("toDate") Instant toDate,
            Pageable pageable);

    @Query("SELECT p FROM PriceBank p WHERE " +
            "p.companyId = :companyId AND " +
            "p.status = 1 AND " +
            "(:itemIds IS NULL OR p.itemId IN :itemIds) " +
            "ORDER BY p.unitPrice ASC")
    Page<PriceBank> searchByItems(
            @Param("companyId") Long companyId,
            @Param("itemIds") List<Long> itemIds,
            Pageable pageable);

    @Query("SELECT p FROM PriceBank p WHERE " +
            "p.companyId = :companyId AND " +
            "p.status = 1 AND " +
            "(:priceSources IS NULL OR p.priceSource IN :priceSources) AND " +
            "(:vendorIds IS NULL OR p.vendorId IN :vendorIds) AND " +
            "(:itemIds IS NULL OR p.itemId IN :itemIds) AND " +
            "(:currencyIds IS NULL OR p.currencyId IN :currencyIds) AND " +
            "(CAST(:fromDate AS date) IS NULL OR CAST(p.effectiveDate AS date) >= :fromDate) AND " +
            "(CAST(:toDate AS date) IS NULL OR CAST(p.effectiveDate AS date) <= :toDate)")
    List<PriceBank> exportReportBySearch(
            @Param("companyId") Long companyId,
            @Param("priceSources") List<Integer> priceSources,
            @Param("vendorIds") List<String> vendorIds,
            @Param("itemIds") List<Long> itemIds,
            @Param("currencyIds") List<String> currencyIds,
            @Param("fromDate") Instant fromDate,
            @Param("toDate") Instant toDate);


    @Query("SELECT p FROM PriceBank p WHERE " +
            "p.companyId = :companyId AND " +
            "p.status = 1 AND " +
            "(:priceSources IS NULL OR p.priceSource IN :priceSources) AND " +
            "(:itemId IS NULL OR p.itemId = :itemId) AND " +
            "(CAST(:fromDate AS date) IS NULL OR CAST(p.effectiveDate AS date) >= :fromDate) AND " +
            "(CAST(:toDate AS date) IS NULL OR CAST(p.effectiveDate AS date) <= :toDate)")
    List<PriceBank> search(
            @Param("companyId") Long companyId,
            @Param("itemId") Long itemId,
            @Param("priceSources") List<Integer> priceSources,
            @Param("fromDate") Instant fromDate,
            @Param("toDate") Instant toDate);

    @Query("SELECT p FROM PriceBank p WHERE p.status = 1 AND " +
            "(:priceSources IS NULL OR p.priceSource IN :priceSources)")
    List<PriceBank> findByPriceSources(@Param("priceSources") List<Integer> priceSources);


    List<PriceBank> findByItemIdAndStatusAndCompanyIdOrderByEffectiveDateDesc(
            Long itemId, int status, Long companyId);

    List<PriceBank> findByVendorIdAndItemIdAndStatusAndCompanyIdOrderByEffectiveDateDesc(
            String vendorId, Long itemId, int status, Long companyId);

    List<PriceBank> findAllByCompanyId(Long companyId);
    List<PriceBank> findAllByCompanyIdAndItemIdInAndStatus(Long companyId, List<Long> ids, Integer status);

    /** Bản ghi tự động của một gói (theo loại chứng từ nguồn) — để cập nhật thay vì tạo trùng. */
    List<PriceBank> findAllByCompanyIdAndSourceTypeAndBiddingPackageIdAndStatus(
            Long companyId, String sourceType, String biddingPackageId, Integer status);

    /** Bản ghi tự động theo mã chứng từ nguồn (phiếu nhập kho#dòng) — để không kéo trùng. */
    @Query("SELECT p.sourceRef FROM PriceBank p WHERE p.companyId = :companyId AND p.sourceType = :sourceType " +
            "AND p.sourceRef IN :sourceRefs")
    List<String> findExistingSourceRefs(@Param("companyId") Long companyId,
                                        @Param("sourceType") String sourceType,
                                        @Param("sourceRefs") Collection<String> sourceRefs);

    /** Công ty đang có dữ liệu ngân hàng giá — phạm vi job kéo giá nhập kho. */
    @Query("SELECT DISTINCT p.companyId FROM PriceBank p WHERE p.status = 1")
    List<Long> findDistinctCompanyIds();
}