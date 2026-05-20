package com.xdp.repository;

import com.xdp.lib.repo.BaseRepo;
import com.xdp.model.Document;
import com.xdp.model.VendorPrequalificationForm;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.time.Instant;
import java.util.Optional;
import java.util.Set;

public interface VendorPrequalificationFormRepo extends  BaseRepo<VendorPrequalificationForm, Long> {

    VendorPrequalificationForm findByTaxCode(String taxCode);

    @Query("SELECT COUNT(v) FROM VendorPrequalificationForm v WHERE TO_CHAR(v.createDate, 'YYYY-MM-DD') = :currentDate")
    int countByDate(@Param("currentDate") String currentDate);
    Integer countAllByCreateDate(Instant createDate);

    Optional<VendorPrequalificationForm> findByIdAndCompanyId(Long id, Long cid);

    @Query(value = "select doc from VendorPrequalificationForm doc " +
            "where doc.companyId = :companyId " +
            "order by doc.createDate desc ")
    Page<VendorPrequalificationForm> search(@Param("companyId") Long companyId,
                                            Pageable pageable);
}