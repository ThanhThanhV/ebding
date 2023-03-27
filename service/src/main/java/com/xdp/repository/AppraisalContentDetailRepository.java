package com.xdp.repository;

import com.xdp.lib.repo.BaseRepo;
import com.xdp.model.AppraisalContentDetail;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AppraisalContentDetailRepository extends BaseRepo<AppraisalContentDetail, String> {
    List<AppraisalContentDetail> findAllByCompanyIdAndDocumentAppraisalReportIdAndStatus
            (Long companyId, String documentAppraisalReportId, int status);
}
