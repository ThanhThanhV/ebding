package com.xdp.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.xdp.bsr.exception.BsrException;
import com.xdp.command.DaReportCreateUpdateCommand;
import com.xdp.command.DaReportStateCommand;
import com.xdp.command.DecisionCommand;
import com.xdp.dto.AppraisalContentDto;
import com.xdp.dto.DaReportShortlistDto;
import com.xdp.dto.DocumentAppraisalReportDto;
import com.xdp.lib.exceptions.BusinessException;
import com.xdp.lib.utils.CompareUtil;
import com.xdp.lib.utils.Loggable;
import com.xdp.lib.utils.MapperUtils;
import com.xdp.model.DocumentAppraisalReport;
import com.xdp.repository.DaReportRepository;
import com.xdp.utils.constant.Constants;
import com.xdp.utils.enums.BiddingReportStateEnum;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.apache.commons.lang.StringUtils;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.validation.ConstraintViolation;
import javax.validation.Validation;
import javax.validation.Validator;
import javax.validation.ValidatorFactory;
import java.text.ParseException;
import java.time.Instant;
import java.util.Date;
import java.util.List;
import java.util.Optional;
import java.util.Set;

@Service
@Log4j2
@RequiredArgsConstructor
public class DocumentAppraisalReportService implements Loggable {
    private final DaReportRepository daReportRepository;
    private final AppraisalContentService appraisalContentService;
    private final ObjectMapper objectMapper;

    @Transactional
    public DocumentAppraisalReportDto create(Long companyId, String actorId, DaReportCreateUpdateCommand command) throws JsonProcessingException {
        //        TODO change Gson to Jackson
       //        TODO validate condition to create
        boolean isExists = daReportRepository.existsByCompanyIdAndBiddingPackageCodeAndStateNotAndStatusAndType
                (companyId, command.getBiddingPackageCode(), BiddingReportStateEnum.CANCELED.getValue(),
                        Constants.ENTITY_ACTIVE, command.getType());
        if(isExists){
            throw new BusinessException("document_appraisal_report_exists");
        }
        validateDecision(command.getBaseInfoLegalInfo());
        validateDecision(command.getGeneralDecisionLegalInfo());
        DocumentAppraisalReport report  = DocumentAppraisalReport.builder()
                .companyId(companyId)
                .biddingPackageCode(command.getBiddingPackageCode())
                .biddingPackageName(command.getBiddingPackageName())
                .vendorSelectionMethod(command.getVendorSelectionMethod())
                .type(command.getType())
                .decisionAddGrounds(command.getDecisionAddGrounds())
                .baseInfoAddGrounds(command.getBaseInfoAddGrounds())
                .vendorSelectionSummary(command.getVendorSelectionSummary())
                .state(BiddingReportStateEnum.NEW.getValue())
                .appraisalTeamPropose(command.getAppraisalTeamPropose())
                .appraisalTeamComment(command.getAppraisalTeamComment())
                .expertDiffOpinionComment(command.getExpertDiffOpinionComment())
                .expertDiffAppraisalComment(command.getExpertDiffAppraisalComment())
                .bidDiffOpinionComment(command.getBidDiffOpinionComment())
                .bidDiffAppraisalComment(command.getBidDiffAppraisalComment())
                .contractType(command.getContractType())
                .biddingType(command.getBiddingType())
                .comment(command.getComment())
                .propose(command.getPropose())
                .createBy(actorId)
                .build();
        if(command.getBaseInfoLegalInfo() != null){
            String baseInfoLegalInfo = objectMapper.writeValueAsString(command.getBaseInfoLegalInfo());
            report.setBaseInfoLegalInfo(baseInfoLegalInfo);
        }
        if(command.getGeneralDecisionLegalInfo() != null){
            String generalDecisionLegalInfo = objectMapper.writeValueAsString(command.getGeneralDecisionLegalInfo());
            report.setGeneralDecisionLegalInfo(generalDecisionLegalInfo);
        }
        if(command.getBidSolicitorPropose() != null){
            String bidSolicitorPropose = objectMapper.writeValueAsString(command.getBidSolicitorPropose());
            report.setBidSolicitorPropose(bidSolicitorPropose);
        }
        if(command.getExpertTeamPropose() != null){
            String expertTeamPropose = objectMapper.writeValueAsString(command.getExpertTeamPropose());
            report.setBidSolicitorPropose(expertTeamPropose);
        }
        if(command.getAppraisalTeamNo() != null){
            String appraisalTeamNo = objectMapper.writeValueAsString(command.getAppraisalTeamNo());
            report.setAppraisalTeamNo(appraisalTeamNo);
        }
        if(command.getTechProEvaluationReport() != null){
            String techProEvaluationReport = objectMapper.writeValueAsString(command.getTechProEvaluationReport());
            report.setTechProEvaluationReport(techProEvaluationReport);
        }
        if(command.getFinanceProposalReport() != null){
            String financeProposalReport = objectMapper.writeValueAsString(command.getFinanceProposalReport());
            report.setTechProEvaluationReport(financeProposalReport);
        }
        DocumentAppraisalReport biddingReport = daReportRepository.save(report);
//        create appraisal content, appraisal content detail
        try{
            appraisalContentService.createOrUpdate(companyId, actorId, biddingReport.getId(),
                    command.getAppraisalContents(), Constants.CMD_CREATE);
        }catch (JsonProcessingException exception){
            throw new BusinessException("Error convert json: " + exception.getMessage());
        }

        return MapperUtils.map(report, DocumentAppraisalReportDto.class);
    }

    @Transactional
    public DocumentAppraisalReportDto update(Long companyId, String actorId, String documentAppraisalReportId,
                                             DaReportCreateUpdateCommand command) throws JsonProcessingException {
        Optional<DocumentAppraisalReport> documentAppraisalReportOptional =
                daReportRepository.findByCompanyIdAndIdAndStatus
                        (companyId, documentAppraisalReportId, Constants.ENTITY_ACTIVE);
        if (documentAppraisalReportOptional.isEmpty()) {
            throw new BusinessException("appraisal_report_not_found");
        }
//        TODO change Gson to Jackson
//        TODO set value by type
        DocumentAppraisalReport documentAppraisalReport = documentAppraisalReportOptional.get();
        if(!CompareUtil.compare(documentAppraisalReport.getBiddingPackageCode(), command.getBiddingPackageCode())){
            boolean isExists = daReportRepository.existsByCompanyIdAndBiddingPackageCodeAndStateNotAndStatusAndType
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
        documentAppraisalReport.setVendorSelectionSummary(command.getVendorSelectionSummary());
        documentAppraisalReport.setAppraisalTeamComment(command.getAppraisalTeamComment());
        documentAppraisalReport.setContractType(command.getContractType());
        documentAppraisalReport.setBiddingType(command.getBiddingType());
        documentAppraisalReport.setModifiedDate(Date.from(Instant.now()));
        documentAppraisalReport.setBidDiffOpinionComment(command.getBidDiffOpinionComment());
        documentAppraisalReport.setBidDiffAppraisalComment(command.getBidDiffAppraisalComment());
        documentAppraisalReport.setExpertDiffOpinionComment(command.getExpertDiffOpinionComment());
        documentAppraisalReport.setExpertDiffAppraisalComment(command.getExpertDiffAppraisalComment());
        documentAppraisalReport.setComment(command.getComment());
        documentAppraisalReport.setAppraisalTeamPropose(command.getAppraisalTeamPropose());
        documentAppraisalReport.setUpdateBy(actorId);
        if(command.getBaseInfoLegalInfo() != null){
            String baseInfoLegalInfo = objectMapper.writeValueAsString(command.getBaseInfoLegalInfo());
            documentAppraisalReport.setBaseInfoLegalInfo(baseInfoLegalInfo);
        }
        if(command.getGeneralDecisionLegalInfo() != null){
            String generalDecisionLegalInfo = objectMapper.writeValueAsString(command.getGeneralDecisionLegalInfo());
            documentAppraisalReport.setGeneralDecisionLegalInfo(generalDecisionLegalInfo);
        }
        if(command.getBidSolicitorPropose() != null){
            String bidSolicitorPropose = objectMapper.writeValueAsString(command.getBidSolicitorPropose());
            documentAppraisalReport.setBidSolicitorPropose(bidSolicitorPropose);
        }
        if(command.getExpertTeamPropose() != null){
            String expertTeamPropose = objectMapper.writeValueAsString(command.getExpertTeamPropose());
            documentAppraisalReport.setExpertTeamPropose(expertTeamPropose);
        }
        if(command.getAppraisalTeamNo() != null){
            String appraisalTeamNo = objectMapper.writeValueAsString(command.getAppraisalTeamNo());
            documentAppraisalReport.setAppraisalTeamNo(appraisalTeamNo);
        }
        if(command.getTechProEvaluationReport() != null){
            String techProEvaluationReport = objectMapper.writeValueAsString(command.getTechProEvaluationReport());
            documentAppraisalReport.setTechProEvaluationReport(techProEvaluationReport);
        }
        if(command.getFinanceProposalReport() != null){
            String financeProposalReport = objectMapper.writeValueAsString(command.getFinanceProposalReport());
            documentAppraisalReport.setTechProEvaluationReport(financeProposalReport);
        }
        DocumentAppraisalReport savedReport = daReportRepository.save(documentAppraisalReport);

        //        create appraisal content, appraisal content detail
        try{
            appraisalContentService.createOrUpdate(companyId, actorId, documentAppraisalReport.getId(),
                    command.getAppraisalContents(), Constants.CMD_UPDATE);
        }catch (JsonProcessingException exception){
            throw new BusinessException("Error convert json: " + exception.getMessage());
        }

        return MapperUtils.map(savedReport, DocumentAppraisalReportDto.class);
    }

    @Transactional(readOnly = true)
    public DocumentAppraisalReportDto findOne(Long companyId, String actorId, String documentAppraisalReportId) {
        Optional<DocumentAppraisalReport> documentAppraisalReportOptional =
                daReportRepository.findByCompanyIdAndIdAndStatus
                        (companyId, documentAppraisalReportId, Constants.ENTITY_ACTIVE);
        if (documentAppraisalReportOptional.isEmpty()) {
            throw new BusinessException("appraisal_report_not_found");
        }
        DocumentAppraisalReport  documentAppraisalReport = documentAppraisalReportOptional.get();
        DocumentAppraisalReportDto dto = MapperUtils.map(documentAppraisalReport, DocumentAppraisalReportDto.class);
        List<AppraisalContentDto> appraisalContentDtos = appraisalContentService.findByDocumentAppraisalReport
                (companyId, documentAppraisalReportId);
        dto.setAppraisalContents(appraisalContentDtos);
        return dto;
    }

    @Transactional(readOnly = true)
    public DocumentAppraisalReport changeState(Long companyId, String actorId,
                                               String documentAppraisalReportId, DaReportStateCommand command) {
        Optional<DocumentAppraisalReport> documentAppraisalReportOptional =
                daReportRepository.findByCompanyIdAndIdAndStatus
                        (companyId, documentAppraisalReportId, Constants.ENTITY_ACTIVE);
        if (documentAppraisalReportOptional.isEmpty()) {
            throw new BusinessException("appraisal_report_not_found");
        }
        DocumentAppraisalReport documentAppraisalReport = documentAppraisalReportOptional.get();
        documentAppraisalReport.setState(command.getNextState());
        documentAppraisalReport.setAppraisalTeamNo(actorId);
        documentAppraisalReport.setModifiedDate(Date.from(Instant.now()));
        return daReportRepository.save(documentAppraisalReport);
    }

    @Transactional(readOnly = true)
    public Page<DaReportShortlistDto> filter(Long companyId, String userId, String query,
                                             List<String> biddingPackageCode,
                                             List<String> state,
                                             List<String> biddingType,
                                             List<String> vendorSelectionMethod,
                                             List<String> contractType,
                                             List<String> type,
                                             Pageable pageable) throws ParseException {
        Page<DocumentAppraisalReport> paged;
        List<DaReportShortlistDto> dto;
        if(StringUtils.isEmpty(query)){
            query = "#";
        }
        if(state == null || state.isEmpty()){
            state = null;
        }
        if(biddingPackageCode == null || biddingPackageCode.isEmpty()){
            biddingPackageCode = null;
        }
        if(biddingType == null || biddingType.isEmpty()){
            biddingType = null;
        }
        if(vendorSelectionMethod == null || vendorSelectionMethod.isEmpty()){
            vendorSelectionMethod = null;
        }
        if(contractType == null || contractType.isEmpty()){
            contractType = null;
        }
        if(type == null || type.isEmpty()){
            type = null;
        }
        paged = daReportRepository.filter(companyId, query, biddingPackageCode, state, type, vendorSelectionMethod,
                biddingType, contractType, null, null, pageable);
        dto = MapperUtils.map(paged.getContent(), DaReportShortlistDto.class);
        return new PageImpl<>(dto, pageable, paged.getTotalElements());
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
//apply for convert json object to json string
    private String convertObject(Object object){
        try{
            if(object == null){
                return null;
            }
            return objectMapper.writeValueAsString(object);
        }catch (JsonProcessingException exception) {
            getLogger().error("error convert json " + exception.getMessage());
            return null;
        }
    }
}
