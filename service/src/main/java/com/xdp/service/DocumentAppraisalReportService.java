package com.xdp.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.google.gson.Gson;
import com.xdp.bsr.exception.BsrException;
import com.xdp.command.DaReportCreateUpdateCommand;
import com.xdp.command.DecisionCommand;
import com.xdp.dto.AppraisalContentDto;
import com.xdp.dto.BiddingReportDto;
import com.xdp.dto.DocumentAppraisalReportDto;
import com.xdp.lib.exceptions.BusinessException;
import com.xdp.lib.utils.CompareUtil;
import com.xdp.lib.utils.MapperUtils;
import com.xdp.model.BiddingReport;
import com.xdp.repository.BiddingReportRepository;
import com.xdp.utils.constant.Constants;
import com.xdp.utils.enums.BiddingReportStateEnum;
import io.vertx.core.json.Json;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.validation.ConstraintViolation;
import javax.validation.Validation;
import javax.validation.Validator;
import javax.validation.ValidatorFactory;
import java.time.Instant;
import java.util.Date;
import java.util.List;
import java.util.Optional;
import java.util.Set;

@Service
@Log4j2
@RequiredArgsConstructor
public class DocumentAppraisalReportService {
    private final BiddingReportRepository biddingReportRepository;
    private final AppraisalContentService appraisalContentService;

    @Transactional
    public BiddingReportDto create(Long companyId, String actorId, DaReportCreateUpdateCommand command) {
        //        TODO change Gson to Jackson
       //        TODO validate condition to create
        boolean isExists = biddingReportRepository.existsByCompanyIdAndBiddingPackageCodeAndStateNotAndStatusAndType
                (companyId, command.getBiddingPackageCode(), BiddingReportStateEnum.CANCELED.getValue(),
                        Constants.ENTITY_ACTIVE, command.getType());
        if(isExists){
            throw new BusinessException("document_appraisal_report_exists");
        }
        validateDecision(command.getBaseInfoLegalInfo());
        validateDecision(command.getGeneralDecisionLegalInfo());
        BiddingReport report  = BiddingReport.builder()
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
                .state(BiddingReportStateEnum.NEW.getValue())
                .propose(command.getPropose())
                .appraisalTeamComment(command.getAppraisalTeamComment())
                .contractType(command.getContractType())
                .biddingType(command.getBiddingType())
                .createBy(actorId)
                .build();
        if(command.getBaseInfoLegalInfo() != null){
            report.setBaseInfoLegalInfo(new Gson().toJson(command.getBaseInfoLegalInfo()));
        }
        if(command.getGeneralDecisionLegalInfo() != null){
            report.setGeneralDecisionLegalInfo(new Gson().toJson(command.getGeneralDecisionLegalInfo()));
        }
        BiddingReport biddingReport = biddingReportRepository.save(report);
//        create appraisal content, appraisal content detail
        try{
            appraisalContentService.createOrUpdate(companyId, actorId, biddingReport.getId(),
                    command.getAppraisalContents(), Constants.CMD_CREATE);
        }catch (JsonProcessingException exception){
            throw new BusinessException("Error convert json: " + exception.getMessage());
        }

        return MapperUtils.map(report, BiddingReportDto.class);
    }

    @Transactional
    public BiddingReportDto update(Long companyId, String actorId, String documentAppraisalReportId,
                                             DaReportCreateUpdateCommand command) {
        Optional<BiddingReport> biddingReportOptional =
                biddingReportRepository.findByCompanyIdAndIdAndStatus
                        (companyId, documentAppraisalReportId, Constants.ENTITY_ACTIVE);
        if (biddingReportOptional.isEmpty()) {
            throw new BusinessException("appraisal_report_not_found");
        }
//        TODO change Gson to Jackson
//        TODO set value by type
        BiddingReport documentAppraisalReport = biddingReportOptional.get();
        if(!CompareUtil.compare(documentAppraisalReport.getBiddingPackageCode(), command.getBiddingPackageCode())){
            boolean isExists = biddingReportRepository.existsByCompanyIdAndBiddingPackageCodeAndStateNotAndStatusAndType
                    (companyId, command.getBiddingPackageCode(), BiddingReportStateEnum.CANCELED.getValue(),
                            Constants.ENTITY_ACTIVE, command.getType());
            if(isExists){
                throw new BusinessException("document_appraisal_report_exists");
            }
        }
        validateDecision(command.getBaseInfoLegalInfo());
        validateDecision(command.getGeneralDecisionLegalInfo());

        documentAppraisalReport.setBiddingPackageCode(command.getBiddingPackageCode());
        documentAppraisalReport.setBiddingPackageName(command.getBiddingPackageName());
        documentAppraisalReport.setVendorSelectionMethod(command.getVendorSelectionMethod());
        documentAppraisalReport.setDecisionAddGrounds(command.getDecisionAddGrounds());
        documentAppraisalReport.setBaseInfoAddGrounds(command.getBaseInfoAddGrounds());
        documentAppraisalReport.setTechProEvaluationReport(command.getTechProEvaluationReport());
        documentAppraisalReport.setFinanceProposalReport(command.getFinanceProposalReport());
        documentAppraisalReport.setVendorSelectionSummary(command.getVendorSelectionSummary());
        documentAppraisalReport.setPropose(command.getPropose());
        documentAppraisalReport.setAppraisalTeamComment(command.getAppraisalTeamComment());
        documentAppraisalReport.setContractType(command.getContractType());
        documentAppraisalReport.setBiddingType(command.getBiddingType());
        documentAppraisalReport.setModifiedDate(Date.from(Instant.now()));
        documentAppraisalReport.setUpdateBy(actorId);
        if(command.getBaseInfoLegalInfo() != null){
            documentAppraisalReport.setBaseInfoLegalInfo(new Gson().toJson(command.getBaseInfoLegalInfo()));
        }
        if(command.getGeneralDecisionLegalInfo() != null){
            documentAppraisalReport.setGeneralDecisionLegalInfo(new Gson().toJson(command.getGeneralDecisionLegalInfo()));
        }
        BiddingReport savedReport = biddingReportRepository.save(documentAppraisalReport);

        //        create appraisal content, appraisal content detail
        try{
            appraisalContentService.createOrUpdate(companyId, actorId, documentAppraisalReport.getId(),
                    command.getAppraisalContents(), Constants.CMD_UPDATE);
        }catch (JsonProcessingException exception){
            throw new BusinessException("Error convert json: " + exception.getMessage());
        }

        return MapperUtils.map(savedReport, BiddingReportDto.class);
    }

    @Transactional(readOnly = true)
    public DocumentAppraisalReportDto findOne(Long companyId, String actorId, String documentAppraisalReportId) {
        Optional<BiddingReport> documentAppraisalReportOptional =
                biddingReportRepository.findByCompanyIdAndIdAndStatus
                        (companyId, documentAppraisalReportId, Constants.ENTITY_ACTIVE);
        if (documentAppraisalReportOptional.isEmpty()) {
            throw new BusinessException("appraisal_report_not_found");
        }
        BiddingReport documentAppraisalReport = documentAppraisalReportOptional.get();
        DocumentAppraisalReportDto dto = MapperUtils.map(documentAppraisalReport, DocumentAppraisalReportDto.class);
        List<AppraisalContentDto> appraisalContentDtos = appraisalContentService.findByDocumentAppraisalReport
                (companyId, documentAppraisalReportId);
        dto.setAppraisalContents(appraisalContentDtos);
        return dto;
    }

    @Transactional(readOnly = true)
    public BiddingReport changeState(Long companyId, String actorId,
                                     String documentAppraisalReportId, String nextState) {
        return null;
    }

    private void validateDecision(List<DecisionCommand> decisions) {
        ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
        Validator validator = factory.getValidator();
        if (decisions != null) {
            for (DecisionCommand letter : decisions) {
                Set<ConstraintViolation<DecisionCommand>> violations = validator.validate(letter);
                if (violations.size() > 0) throw new BsrException(400, "Validate error");
            }
        }
    }
}
