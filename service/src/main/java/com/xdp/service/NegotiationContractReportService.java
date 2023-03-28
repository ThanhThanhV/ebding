package com.xdp.service;

import com.google.gson.Gson;
import com.xdp.bsr.exception.BsrException;
import com.xdp.command.DecisionCommand;
import com.xdp.command.NegoCreateUpdateCommand;
import com.xdp.dto.BiddingReportDto;
import com.xdp.dto.NegotiationContractReportDto;
import com.xdp.lib.exceptions.BusinessException;
import com.xdp.lib.utils.MapperUtils;
import com.xdp.model.BiddingReport;
import com.xdp.model.NegotiationContractReport;
import com.xdp.repository.BiddingReportRepository;
import com.xdp.repository.NegotiationContractReportRepository;
import com.xdp.utils.constant.Constants;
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
public class NegotiationContractReportService {
    private final BiddingReportRepository biddingReportRepository;
    private final NegotiationContractReportRepository negotiationContractReportRepository;
    private final AppraisalContentService appraisalContentService;

    @Transactional
    public NegotiationContractReportDto createNego(Long companyId, String actorId, NegoCreateUpdateCommand command) {
        //        TODO change Gson to Jackson
       //        TODO validate condition to create
        NegotiationContractReport report  =  NegotiationContractReport.builder()
                .companyId(companyId)
                .biddingCode(command.getBiddingCode())
                .type(command.getType())
                .partCode(command.getPartCode())
                .relateContent(command.getRelateContent())
                .tenderNoticeContent(command.getTenderNoticeContent())
                .negotiationBuyer(null)
                .negotiationVendor(null)
                .negotiationDate(command.getNegotiationDate())
                .contact(command.getContact())
                .selectionPlanId(command.getSelectionPlanId())
                .reportContent(command.getReportContent())
                .expertTeam(null)
                .decision(null)
                .negotiationDecision(null)
                .clarifyContent(command.getClarifyContent())
                .clarifyContentDetail(null)
                .situationReport(command.getSituationReport())
                .requestComment(command.getRequestComment())
                .requestContent(command.getRequestContent())
                .negoRequest(null)
                .budgetAdjust(null)
                .budgetAdjustComment(command.getBudgetAdjustComment())
                .budgetAdjustContent(command.getBudgetAdjustContent())
                .budgetAdjustDecision(null)
                .estimateBudgetAdjustValue(command.getEstimateBudgetAdjustValue())
                .estimateBudgetAdjustUnit(command.getEstimateBudgetAdjustUnit())
                .teamSign(null)
                .build();
        if(command.getNegotiationBuyer() != null){
            report.setNegotiationBuyer(new Gson().toJson(command.getNegotiationBuyer()));
        }
        if(command.getNegotiationVendor() != null){
            report.setNegotiationVendor(new Gson().toJson(command.getNegotiationVendor()));
        }
        if(command.getExpertTeam() != null){
            report.setExpertTeam(new Gson().toJson(command.getExpertTeam()));
        }
        if(command.getDecision() != null){
            report.setDecision(new Gson().toJson(command.getDecision()));
        }
        if(command.getNegotiationDecision() != null){
            report.setNegotiationDecision(new Gson().toJson(command.getNegotiationDecision()));
        }
        if (command.getClarifyContentDetail() != null) {
            report.setClarifyContentDetail(new Gson().toJson(command.getClarifyContentDetail()));
        }
        if (command.getNegoRequest() != null) {
            report.setNegoRequest(new Gson().toJson(command.getNegoRequest()));
        }

        if (command.getBudgetAdjust() != null) {
            report.setBudgetAdjust(new Gson().toJson(command.getBudgetAdjust()));
        }
        if (command.getBudgetAdjustDecision() != null) {
            report.setBudgetAdjustDecision(new Gson().toJson(command.getBudgetAdjustDecision()));
        }
        if (command.getTeamSign() != null) {
            report.setTeamSign(new Gson().toJson(command.getTeamSign()));
        }



        NegotiationContractReport negotiationContractReport = negotiationContractReportRepository.save(report);
//        create appraisal content, appraisal content detail;

        return MapperUtils.map(negotiationContractReport, NegotiationContractReportDto.class);
    }

    @Transactional
    public NegotiationContractReportDto updateNego(Long companyId, String actorId, String negotiationContractReportId,
                                   NegoCreateUpdateCommand command) {
        Optional<NegotiationContractReport> check =
                negotiationContractReportRepository.findById(negotiationContractReportId);
        if (check.isEmpty()) {
            throw new BusinessException("appraisal_report_not_found");
        }

        NegotiationContractReport report = check.get();
        report.setCompanyId(companyId);
        report.setBiddingCode(command.getBiddingCode());
        report.setType(command.getType());
        report.setPartCode(command.getPartCode());
        report.setRelateContent(command.getRelateContent());
        report.setTenderNoticeContent(command.getTenderNoticeContent());
        report.setNegotiationDate(command.getNegotiationDate());
        report.setContact(command.getContact());
        report.setSelectionPlanId(command.getSelectionPlanId());
        report.setReportContent(command.getReportContent());
        report.setClarifyContent(command.getClarifyContent());
        report.setSituationReport(command.getSituationReport());
        report.setRequestComment(command.getRequestComment());
        report.setRequestContent(command.getRequestContent());
        report.setBudgetAdjustComment(command.getBudgetAdjustComment());
        report.setBudgetAdjustContent(command.getBudgetAdjustContent());
        report.setEstimateBudgetAdjustValue(command.getEstimateBudgetAdjustValue());
        report.setEstimateBudgetAdjustUnit(command.getEstimateBudgetAdjustUnit());
        if(command.getNegotiationBuyer() != null){
            report.setNegotiationBuyer(new Gson().toJson(command.getNegotiationBuyer()));
        }
        if(command.getNegotiationVendor() != null){
            report.setNegotiationVendor(new Gson().toJson(command.getNegotiationVendor()));
        }
        if(command.getExpertTeam() != null){
            report.setExpertTeam(new Gson().toJson(command.getExpertTeam()));
        }
        if(command.getDecision() != null){
            report.setDecision(new Gson().toJson(command.getDecision()));
        }
        if(command.getNegotiationDecision() != null){
            report.setNegotiationDecision(new Gson().toJson(command.getNegotiationDecision()));
        }
        if (command.getClarifyContentDetail() != null) {
            report.setClarifyContentDetail(new Gson().toJson(command.getClarifyContentDetail()));
        }
        if (command.getNegoRequest() != null) {
            report.setNegoRequest(new Gson().toJson(command.getNegoRequest()));
        }

        if (command.getBudgetAdjust() != null) {
            report.setBudgetAdjust(new Gson().toJson(command.getBudgetAdjust()));
        }
        if (command.getBudgetAdjustDecision() != null) {
            report.setBudgetAdjustDecision(new Gson().toJson(command.getBudgetAdjustDecision()));
        }
        if (command.getTeamSign() != null) {
            report.setTeamSign(new Gson().toJson(command.getTeamSign()));
        }
        NegotiationContractReport negotiationContractReport = negotiationContractReportRepository.save(report);
//        create appraisal content, appraisal content detail;

        return MapperUtils.map(negotiationContractReport, NegotiationContractReportDto.class);
    }

    @Transactional(readOnly = true)
    public NegotiationContractReportDto findOneNego(Long companyId, String actorId, String negotiationContractReportId) {
        Optional<NegotiationContractReport> check =
                negotiationContractReportRepository.findById(negotiationContractReportId);
        if(check.isEmpty()){
            throw new BusinessException("appraisal_report_not_found");
        }
        NegotiationContractReport result = check.get();
        return MapperUtils.map(result, NegotiationContractReportDto.class);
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
