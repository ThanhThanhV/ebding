package com.xdp.repository;

import com.xdp.model.SupplierSelectionResult;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface SupplierSelectionResultRepo extends JpaRepository<SupplierSelectionResult, Long> {

    boolean existsByCompanyIdAndBiddingPackageCode(Long companyId, String biddingPackageCode);

    List<SupplierSelectionResult> findByCompanyId(Long companyId);

    Optional<SupplierSelectionResult> findByCompanyIdAndBiddingPackageCode(Long companyId, String packageCode);

    Optional<SupplierSelectionResult> findByCompanyIdAndStatusAndProcessInstanceId(Long cid, Integer activeStatus, long processInstanceId);

    Page<SupplierSelectionResult> findAll(Specification<SupplierSelectionResult> spec, Pageable pageable);
}
