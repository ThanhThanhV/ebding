package com.xdp.repository;

import com.xdp.lib.repo.BaseRepo;
import com.xdp.model.SupplierPreQualificationForm;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface SupplierPreQualificationFormRepo extends BaseRepo<SupplierPreQualificationForm, Long> {

    /** Toàn bộ hồ sơ sơ tuyển của công ty — dùng chuyển itemId trong JSON sang danh mục MD mới (ItemCatalogMigrationService). */
    java.util.List<SupplierPreQualificationForm> findAllByCompanyId(Long companyId);

    @Query("SELECT f FROM SupplierPreQualificationForm f " +
            "WHERE f.companyId = :cid AND " +
            "(COALESCE(:state, '') = '' OR f.state = :state) AND " +
            "(COALESCE(:search, '') = '' OR " +
            "LOWER(CONCAT(COALESCE(f.name, ''), ' ', COALESCE(f.businessRegistration, ''))) LIKE LOWER(CONCAT('%', :search, '%'))) AND " +
            "(COALESCE(:taxNumber, '') = '' OR LOWER(f.taxNumber) LIKE LOWER(CONCAT('%', :taxNumber, '%')))")
    Page<SupplierPreQualificationForm> filter(@Param("cid") Long cid,
                                              @Param("search") String search,
                                              @Param("taxNumber") String taxNumber,
                                              @Param("state") String state,
                                              Pageable pageable);


    Optional<SupplierPreQualificationForm> findByCompanyIdAndStatusAndId(Long cid, int entityActive, long processInstanceId);
}
