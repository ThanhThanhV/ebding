package com.xdp.repository;

import com.xdp.lib.repo.BaseRepo;
import com.xdp.model.BidOpenRequestReport;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface BoRequestReportRepository extends BaseRepo<BidOpenRequestReport, Long> {
    Optional<BidOpenRequestReport> findByCompanyIdAndUuidAndStatus(Long companyId, String id, int status);

    boolean existsByCompanyIdAndBiddingPackageCodeAndStatusAndBorrStateNot
            (Long companyId, String biddingPackageCode, int status, String borrState);

    List<BidOpenRequestReport> findAllByCompanyIdAndBiddingPackageCodeAndStatus
            (Long companyId, String biddingPackageCode, int status);

    Optional<BidOpenRequestReport> findByUuid(String uuid);

    Optional<BidOpenRequestReport> findByCompanyIdAndStatusAndProcessInstanceId(Long cid, Integer status, Long pid);
}
