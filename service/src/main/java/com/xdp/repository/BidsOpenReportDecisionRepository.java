package com.xdp.repository;

import com.xdp.lib.repo.BaseRepo;
import com.xdp.model.BidsOpenReport;
import com.xdp.model.BidsOpenReportDecision;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface BidsOpenReportDecisionRepository extends BaseRepo<BidsOpenReportDecision, String> {

    List<BidsOpenReportDecision> findByBidsOpenReportId(String bidsOpenReportId);
}
