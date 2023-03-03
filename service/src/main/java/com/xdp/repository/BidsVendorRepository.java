package com.xdp.repository;

import com.xdp.lib.repo.BaseRepo;
import com.xdp.model.BidsVendor;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface BidsVendorRepository extends BaseRepo<BidsVendor, String> {
    List<BidsVendor> findAllByCompanyIdAndBidsOpenReportIdAndStatus
            (Long companyId, String bidsOpenReportId, int status);
}
