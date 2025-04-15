package com.xdp.repository;

import com.xdp.lib.repo.BaseRepo;
import com.xdp.model.SupplierPreQualificationForm;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface SupplierPreQualificationFormRepo extends BaseRepo<SupplierPreQualificationForm, Long> {

    @Query("select f from SupplierPreQualificationForm f " +
            "where (lower(concat(coalesce(f.name, ''), ' ', coalesce(f.taxNumber, ''), ' ',coalesce(f.businessRegistration, ''), ' ')) " +
            "like lower(concat('%', :search, '%'))  " +
            "or (coalesce(:search, '#') = '#')) ")
    Page<SupplierPreQualificationForm> filter(@Param("search") String search, Pageable pageable);
}
