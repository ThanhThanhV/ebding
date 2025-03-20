package com.xdp.repository;

import com.xdp.model.PriceStandard;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PriceStandardRepository extends JpaRepository<PriceStandard, Long> {
    Page<PriceStandard> findByCompanyId(Long companyId, Pageable pageable);

    List<PriceStandard> findAllByCompanyId(Long companyId);

    @Query("SELECT p FROM PriceStandard p WHERE p.state = :state ORDER BY p.approvedDate DESC")
    List<PriceStandard> findLatestApproved(@Param("state") String state);

    List<PriceStandard> findAllByState(@Param("state") String state);

    Long id(Long id);
}