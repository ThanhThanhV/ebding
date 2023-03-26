package com.xdp.repository;

import com.xdp.lib.repo.BaseRepo;
import com.xdp.model.DocumentAppraisalReport;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface DocumentAppraisalReportRepository extends BaseRepo<DocumentAppraisalReport, String> {
    Optional<DocumentAppraisalReport> findByCompanyIdAndIdAndStatus(Long companyId, String id, int status);
}
