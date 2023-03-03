package com.xdp.repository;

import com.xdp.lib.repo.BaseRepo;
import com.xdp.model.BidsBaseInfo;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface BidsBaseInfoRepository extends BaseRepo<BidsBaseInfo, String> {
    List<BidsBaseInfo> findAllByCompanyIdAndBidsOpenReportIdAndStatus
            (Long companyId, String bidsOpenReportId, int status);
}
