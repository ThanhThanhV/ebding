package com.xdp.repository;

import com.xdp.lib.repo.BaseRepo;
import com.xdp.model.AppraisalContent;
import org.springframework.stereotype.Repository;

import java.util.List;


@Repository
public interface AppraisalContentRepository extends BaseRepo<AppraisalContent, String> {
    List<AppraisalContent> findAllByCompanyIdAndDocumentAppraisalReportIdAndStatus
            (Long companyId, String documentAppraisalReportId, int status);
}
