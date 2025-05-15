package com.xdp.repository;

import com.xdp.model.ActionHistory;
import com.xdp.model.PriceStandard;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PriceStandardRepository extends JpaRepository<PriceStandard, Long> {
    Page<PriceStandard> findByCompanyId(Long companyId, Pageable pageable);

    List<PriceStandard> findAllByCompanyId(Long companyId);

    @Query("SELECT p FROM PriceStandard p WHERE p.state = :state and p.status =:status ORDER BY p.approvedDate DESC")
    List<PriceStandard> findLatestApproved(@Param("state") String state,@Param("status") Integer status);

    @Query("SELECT p FROM PriceStandard p WHERE p.status = :status ")
    List<PriceStandard> findByStatus(@Param("status") Integer status);

    Long id(Long id);

    Optional<PriceStandard> findByCompanyIdAndStatusAndProcessInstanceId(Long cid, Integer activeStatus, long processInstanceId);
}