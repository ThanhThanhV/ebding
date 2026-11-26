package com.xdp.repository;

import com.xdp.model.PriceStandardDetail;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PriceStandardDetailRepository extends JpaRepository<PriceStandardDetail, Long> {
    List<PriceStandardDetail> findByPriceStandardId(Long companyId);

    /** Toàn bộ chi tiết giá chuẩn của công ty — dùng chuyển id hàng sang danh mục MD mới (ItemCatalogMigrationService). */
    List<PriceStandardDetail> findAllByCompanyId(Long companyId);
}