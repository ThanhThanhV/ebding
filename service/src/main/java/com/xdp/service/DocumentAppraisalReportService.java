package com.xdp.service;

import com.xdp.command.DaReportCreateUpdateCommand;
import com.xdp.lib.exceptions.BusinessException;
import com.xdp.model.DocumentAppraisalReport;
import com.xdp.repository.DocumentAppraisalReportRepository;
import com.xdp.utils.constant.Constants;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.Date;
import java.util.Optional;

@Service
@Log4j2
@RequiredArgsConstructor
public class DocumentAppraisalReportService {
    private final DocumentAppraisalReportRepository documentAppraisalReportRepository;
    private final AppraisalContentService appraisalContentService;

    @Transactional
    public DocumentAppraisalReport create(Long companyId, String actorId, DaReportCreateUpdateCommand command) {
//        TODO validate condition to create
        DocumentAppraisalReport report = DocumentAppraisalReport.builder()
                .companyId(companyId)
                .biddingPackageCode(command.getBiddingPackageCode())
                .biddingPackageName(command.getBiddingPackageName())
                .vendorSelectionMethod(command.getVendorSelectionMethod())
                .type(command.getType())
                .decisionAddGrounds(command.getDecisionAddGrounds())
                .baseInfoAddGrounds(command.getBaseInfoAddGrounds())
                .techProEvaluationReport(command.getTechProEvaluationReport())
                .financeProposalReport(command.getFinanceProposalReport())
                .vendorSelectionSummary(command.getVendorSelectionSummary())
                .propose(command.getPropose())
                .appraisalTeamComment(command.getAppraisalTeamComment())
                .generalDecisionLegalInfo(command.getLegalBases().get(0).toString())
                .baseInfoLegalInfo(command.getLegalBases().get(1).toString())
                .createBy(actorId)
                .build();
        DocumentAppraisalReport documentAppraisalReport = documentAppraisalReportRepository.save(report);

//        create appraisal content, appraisal content detail
        appraisalContentService.createOrUpdate(companyId, actorId, documentAppraisalReport.getId(),
                command.getAppraisalContents(), Constants.CMD_CREATE);

        return documentAppraisalReport;
    }

    @Transactional
    public DocumentAppraisalReport update(Long companyId, String actorId, String documentAppraisalReportId,
                                          DaReportCreateUpdateCommand command) {
        Optional<DocumentAppraisalReport> documentAppraisalReportOptional =
                documentAppraisalReportRepository.findByCompanyIdAndIdAndStatus
                        (companyId, documentAppraisalReportId, Constants.ENTITY_ACTIVE);
        if(documentAppraisalReportOptional.isEmpty()){
            throw new BusinessException("appraisal_report_not_found");
        }
//        TODO set value by type
        DocumentAppraisalReport documentAppraisalReport = documentAppraisalReportOptional.get();
        documentAppraisalReport.setBiddingPackageCode(command.getBiddingPackageCode());
        documentAppraisalReport.setBiddingPackageName(command.getBiddingPackageName());
        documentAppraisalReport.setVendorSelectionMethod(command.getVendorSelectionMethod());
        documentAppraisalReport.setDecisionAddGrounds(command.getDecisionAddGrounds());
        documentAppraisalReport.setTechProEvaluationReport(command.getTechProEvaluationReport());
        documentAppraisalReport.setFinanceProposalReport(command.getFinanceProposalReport());
        documentAppraisalReport.setVendorSelectionSummary(command.getVendorSelectionSummary());
        documentAppraisalReport.setPropose(command.getPropose());
        documentAppraisalReport.setAppraisalTeamComment(command.getAppraisalTeamComment());
//        convert string to json
        documentAppraisalReport.setGeneralDecisionLegalInfo(command.getLegalBases().get(0).toString());
        documentAppraisalReport.setBaseInfoLegalInfo(command.getLegalBases().get(1).toString());
        documentAppraisalReport.setModifiedDate(Date.from(Instant.now()));
        documentAppraisalReport.setUpdateBy(actorId);
        DocumentAppraisalReport savedReport = documentAppraisalReportRepository.save(documentAppraisalReport);

        //        create appraisal content, appraisal content detail
        appraisalContentService.createOrUpdate(companyId, actorId, documentAppraisalReport.getId(),
                command.getAppraisalContents(), Constants.CMD_UPDATE);
        return savedReport;
    }

    @Transactional(readOnly = true)
    public DocumentAppraisalReport findOne(Long companyId, String actorId, String documentAppraisalReportId) {
        Optional<DocumentAppraisalReport> documentAppraisalReportOptional =
                documentAppraisalReportRepository.findByCompanyIdAndIdAndStatus
                        (companyId, documentAppraisalReportId, Constants.ENTITY_ACTIVE);
        if(documentAppraisalReportOptional.isEmpty()){
            throw new BusinessException("appraisal_report_not_found");
        }
        return documentAppraisalReportOptional.get();
    }

    @Transactional(readOnly = true)
    public DocumentAppraisalReport changeState(Long companyId, String actorId,
                                               String documentAppraisalReportId, String nextState) {
        return null;
    }

    private String convertToJson(String source){
        return null;
    }
}
