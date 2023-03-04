package com.xdp.repository;

import com.xdp.lib.repo.BaseRepo;
import com.xdp.model.BidsOpenReport;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface BidsOpenReportRepository extends BaseRepo<BidsOpenReport, String> {
    Optional<BidsOpenReport> findByCompanyIdAndIdAndStatus(Long companyId, String id, int status);
    boolean existsByCompanyIdAndBiddingPackageCodeAndTypeAndStatus
            (Long companyId, String biddingPackageCode, String type, int status);
    Optional<BidsOpenReport> findByCompanyIdAndBiddingPackageCodeAndTypeAndStatus
            (Long companyId, String biddingPackageCode, String type, int status);
}
