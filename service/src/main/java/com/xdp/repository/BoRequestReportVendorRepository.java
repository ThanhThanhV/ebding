package com.xdp.repository;

import com.xdp.lib.repo.BaseRepo;
import com.xdp.model.BoRequestReportVendor;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface BoRequestReportVendorRepository extends BaseRepo<BoRequestReportVendor, String> {
    List<BoRequestReportVendor> findAllByCompanyIdAndBidOpenRequestReportIdAndStatus
            (Long companyId, String bidOpenRequestReportId, int status);
}
