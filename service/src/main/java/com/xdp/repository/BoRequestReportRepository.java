package com.xdp.repository;

import com.xdp.lib.repo.BaseRepo;
import com.xdp.model.BidOpenRequestReport;
import org.springframework.stereotype.Repository;

@Repository
public interface BoRequestReportRepository extends BaseRepo<BidOpenRequestReport, String> {
}
