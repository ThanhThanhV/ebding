package com.xdp.repository;

import com.xdp.lib.repo.BaseRepo;
import com.xdp.model.BidsOpenReport;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface BidsOpenReportRepository extends BaseRepo<BidsOpenReport, String> {
    Optional<BidsOpenReport> findByCompanyIdAndIdAndStatus(Long companyId, String id, int status);
    boolean existsByCompanyIdAndBiddingPackageCodeAndTypeAndStatusAndStateNot
            (Long companyId, String biddingPackageCode, String type, int status, String state);
    Optional<BidsOpenReport> findByCompanyIdAndBiddingPackageCodeAndTypeAndStatus
            (Long companyId, String biddingPackageCode, String type, int status);
    List<BidsOpenReport> findAllByCompanyIdAndBiddingPackageCodeAndStatus
            (Long companyId, String biddingPackageCode, int status);

}
