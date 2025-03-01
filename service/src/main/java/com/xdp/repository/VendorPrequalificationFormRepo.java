package com.xdp.repository;

import com.xdp.lib.repo.BaseRepo;
import com.xdp.model.VendorPrequalificationForm;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.Date;
import java.util.Optional;

public interface VendorPrequalificationFormRepo extends  BaseRepo<VendorPrequalificationForm, Long> {

    VendorPrequalificationForm findByTaxCode(String taxCode);

    @Query("SELECT COUNT(v) FROM VendorPrequalificationForm v WHERE TO_CHAR(v.createDate, 'YYYY-MM-DD') = :currentDate")
    int countByDate(@Param("currentDate") String currentDate);
    Integer countAllByCreateDate(Date createDate);

    Optional<VendorPrequalificationForm> findByIdAndCompanyId(Long id, Long cid);

}