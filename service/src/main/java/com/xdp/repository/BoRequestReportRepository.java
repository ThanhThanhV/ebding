package com.xdp.repository;

import com.xdp.lib.repo.BaseRepo;
import com.xdp.model.BidOpenRequestReport;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface BoRequestReportRepository extends BaseRepo<BidOpenRequestReport, String> {
    Optional<BidOpenRequestReport> findByCompanyIdAndIdAndStatus(Long companyId, String id, int status);

    boolean existsByCompanyIdAndBiddingPackageCodeAndStatusAndStateNot
            (Long companyId, String biddingPackageCode, int status, String state);

    List<BidOpenRequestReport> findAllByCompanyIdAndBiddingPackageCodeAndStatus
            (Long companyId, String biddingPackageCode, int status);
}
