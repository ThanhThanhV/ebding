package com.xdp.repository;

import com.xdp.lib.repo.BaseRepo;
import com.xdp.model.SupplierSelectionResult;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface SupplierSelectionResultRepo
        extends BaseRepo<SupplierSelectionResult, String>, JpaSpecificationExecutor<SupplierSelectionResult> {

    boolean existsByCompanyIdAndBiddingPackageCode(Long companyId, String biddingPackageCode);

    Optional<SupplierSelectionResult> findByCompanyIdAndBiddingPackageCode(Long companyId, String packageCode);
}
