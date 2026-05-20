package com.xdp.repository;

import com.xdp.lib.repo.BaseRepo;
import com.xdp.model.BidsBaseInfo;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface BidsBaseInfoRepository extends BaseRepo<BidsBaseInfo, String> {
    List<BidsBaseInfo> findAllByCompanyIdAndBidsOpenReportIdAndStatus(
            @Param("companyId") Long companyId,
            @Param("bidsOpenReportId") String bidsOpenReportId,
            @Param("status") int status);
}
