package com.xdp.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.xdp.command.*;
import com.xdp.dto.*;
import com.xdp.event.AsyncChangeStateEvent;
import com.xdp.event.AsyncCompleteAndCreateCheckListEvent;
import com.xdp.event.AsyncUpdateCheckListEvent;
import com.xdp.lib.dto.RequestContext;
import com.xdp.lib.exceptions.BusinessException;
import com.xdp.lib.utils.CompareUtil;

import com.xdp.lib.utils.MapperUtils;
import com.xdp.lib.utils.StaticContextAccessor;
import com.xdp.model.*;
import com.xdp.repository.BiddingPackageRepository;
import com.xdp.repository.DaReportRepository;
import com.xdp.repository.DataProcessAutoCallRepo;
import com.xdp.utils.MapUtils;
import com.xdp.utils.constant.Constants;
import com.xdp.utils.constant.ValidationCode;
import com.xdp.utils.enums.*;
import com.xdp.workflow.sdk.service.WorkflowService;
import io.vertx.core.json.JsonObject;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import java.sql.Timestamp;
import java.text.ParseException;
import java.time.Instant;
import java.util.*;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

@Service
@Slf4j
@RequiredArgsConstructor
public class DocumentAppraisalReportService  {
    private static final Logger LOGGER = LoggerFactory.getLogger(DocumentAppraisalReportService.class);
    private final DaReportRepository daReportRepository;
    private final AppraisalContentService appraisalContentService;
    private final BiddingPackageRepository biddingPackageRepository;
    private final ObjectMapper objectMapper;
    private final PermissionService permissionService;
    private final ApplicationEventPublisher applicationEventPublisher;
    private final DataProcessAutoCallRepo dataProcessAutoCallRepo;

    private final WorkflowService workflowService;

    /** Lazy: tránh vòng phụ thuộc bean; chỉ dùng khi báo cáo thẩm định KQLCNT được duyệt. */
    @org.springframework.beans.factory.annotation.Autowired
    @org.springframework.context.annotation.Lazy
    private PriceBankSyncService priceBankSyncService;

    @Transactional
    public DocumentAppraisalReportDto create(Long companyId, String actorId, DaReportCreateUpdateCommand command) throws JsonProcessingException {
        //        TODO validate condition to create
        boolean isExists = daReportRepository.existsByCompanyIdAndBiddingPackageCodeAndDarStateNotAndStatusAndType
                (companyId, command.getBiddingPackageCode(), BiddingReportStateEnum.CANCELED.getValue(),
                        Constants.ENTITY_ACTIVE, command.getType());
        if (isExists) {
            throw new BusinessException("document_appraisal_report_exists");
        }
        validateDecision(command.getBaseInfoLegalInfo());
        validateDecision(command.getGeneralDecisionLegalInfo());
        DocumentAppraisalReport report = DocumentAppraisalReport.builder()
                .companyId(companyId)
                .biddingPackageCode(command.getBiddingPackageCode())
                .biddingPackageName(command.getBiddingPackageName())
                .vendorSelectionMethod(command.getVendorSelectionMethod())
                .type(command.getType())
                .decisionAddGrounds(command.getDecisionAddGrounds())
                .baseInfoAddGrounds(command.getBaseInfoAddGrounds())
                .vendorSelectionSummary(command.getVendorSelectionSummary())
                .darState(BiddingReportStateEnum.NEW.getValue())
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
                .winningValue(command.getWinningValue())
                .createBy(actorId)
                .reportNumber(command.getReportNumber())
                .reportDate(command.getReportDate())
                .build();
        if (command.getBaseInfoLegalInfo() != null) {
            report.setBaseInfoLegalInfo(convertObject(command.getBaseInfoLegalInfo()));
        }
        if (command.getGeneralDecisionLegalInfo() != null) {
            report.setGeneralDecisionLegalInfo(convertObject(command.getGeneralDecisionLegalInfo()));
        }
        if (command.getBidSolicitorPropose() != null) {
            report.setBidSolicitorPropose(convertObject(command.getBidSolicitorPropose()));
        }
        if (command.getAppraisalTeamNo() != null) {
            report.setAppraisalTeamNo(convertObject(command.getAppraisalTeamNo()));
        }
        if (command.getTechProEvaluationReport() != null) {
            report.setTechProEvaluationReport(convertObject(command.getTechProEvaluationReport()));
        }
        if (command.getFinanceProposalReport() != null) {
            report.setFinanceProposalReport(convertObject(command.getFinanceProposalReport()));
        }
        if (command.getProposeContractor() != null) {
            report.setProposeContractor(convertObject(command.getProposeContractor()));
        }

        DocumentAppraisalReport biddingReport = daReportRepository.save(report);

        String entityName = Pattern.compile("(?=\\p{Upper})").splitAsStream(
                DocumentAppraisalReport.class.getSimpleName()).map(String::toLowerCase).collect(Collectors.joining("_"));
        Map<String, Object> variables = MapUtils.processMapperData(JsonObject.mapFrom(biddingReport).getMap());

        workflowService.startRequest(RequestContext.of(companyId, actorId), report.getId(), entityName, entityName, report.getBiddingPackageCode(), variables);
//        create appraisal content, appraisal content detail
        try {
            appraisalContentService.createOrUpdate(companyId, actorId, biddingReport.getId()+"",
                    command.getAppraisalContents(), Constants.CMD_CREATE);
        } catch (JsonProcessingException exception) {
            throw new BusinessException("Error convert json: " + exception.getMessage());
        }
        Optional<BiddingPackage> biddingPackageOptional = biddingPackageRepository.findByCodeAndStatus(biddingReport.getBiddingPackageCode(), Constants.ENTITY_ACTIVE);
        if (biddingPackageOptional.isPresent()) {
            if (command.getType().equals("APPRAISAL_TECH_PROPOSAL")) {
                // Check list
                CheckListCompleteCommand completeCheckListDto = CheckListCompleteCommand.builder()
                        .type(Objects.equals(biddingPackageOptional.get().getOverCostEstimate(), "UNDER_ESTIMATE_COST")
                                ? CheckListTypeEnum.CHECK_LIST_TYPE_270.getValue() : CheckListTypeEnum.CHECK_LIST_TYPE_530.getValue())
                        .refType(DocumentAppraisalReport.class.getSimpleName())
                        .refId(biddingReport.getBiddingPackageCode())
                        .state(ObjectAssignStateEnum.COMPLETED.getValue())
                        .userId(biddingReport.getCreateBy())
                        .hardComplete(com.xdp.utils.constant.Constants.FORCE_UPDATE)
                        .build();
                CheckListCreateCommand createCheckListDto = new CheckListCreateCommand();

                createCheckListDto = CheckListCreateCommand.builder()
                        .biddingPackageCode(biddingReport.getBiddingPackageCode())
                        .type(Objects.equals(biddingPackageOptional.get().getOverCostEstimate(), "UNDER_ESTIMATE_COST")
                                ? CheckListTypeEnum.CHECK_LIST_TYPE_280.getValue() : CheckListTypeEnum.CHECK_LIST_TYPE_540.getValue())
                        .refType(DocumentAppraisalReport.class.getSimpleName())
                        .refId(biddingReport.getBiddingPackageCode())
                        .payload(CheckListPayloadDto.builder()
                                .type(BiddingPackage.class.getSimpleName())
                                .code(biddingReport.getBiddingPackageCode())
                                .name(StaticContextAccessor.getBean(BiddingPackageService.class).getBiddingPackageNameByCode(companyId, biddingReport.getBiddingPackageCode()))
                                .build()
                        )
                        .requireDone(com.xdp.utils.constant.Constants.REQUIRE_ALL)
                        .masterUid(biddingReport.getCreateBy())
                        .title("Trình ký Báo cáo thẩm định Đánh giá HSĐXKT")
                        .involve(List.of(biddingReport.getCreateBy()))
                        .build();


                CheckListCompleteAndCreateCommand checkListCompleteAndCreateCommand = CheckListCompleteAndCreateCommand.builder()
                        .completeCommand(completeCheckListDto)
                        .createCommand(createCheckListDto)
                        .build();

                applicationEventPublisher.publishEvent(new AsyncCompleteAndCreateCheckListEvent(this, companyId, 0, null, checkListCompleteAndCreateCommand));

            } else {
                // Check list
                CheckListCompleteCommand completeCheckListDto = CheckListCompleteCommand.builder()
                        .type(Objects.equals(biddingPackageOptional.get().getOverCostEstimate(), "UNDER_ESTIMATE_COST")
                                ? CheckListTypeEnum.CHECK_LIST_TYPE_400.getValue() : CheckListTypeEnum.CHECK_LIST_TYPE_530.getValue())
                        .refType(DocumentAppraisalReport.class.getSimpleName())
                        .refId(biddingReport.getBiddingPackageCode())
                        .state(ObjectAssignStateEnum.COMPLETED.getValue())
                        .userId(biddingReport.getCreateBy())
                        .hardComplete(com.xdp.utils.constant.Constants.FORCE_UPDATE)
                        .build();
                CheckListCreateCommand createCheckListDto = new CheckListCreateCommand();

                createCheckListDto = CheckListCreateCommand.builder()
                        .biddingPackageCode(biddingReport.getBiddingPackageCode())
                        .type(Objects.equals(biddingPackageOptional.get().getOverCostEstimate(), "UNDER_ESTIMATE_COST")
                                ? CheckListTypeEnum.CHECK_LIST_TYPE_410.getValue() : CheckListTypeEnum.CHECK_LIST_TYPE_540.getValue())
                        .refType(DocumentAppraisalReport.class.getSimpleName())
                        .refId(biddingReport.getBiddingPackageCode())
                        .payload(CheckListPayloadDto.builder()
                                .type(BiddingPackage.class.getSimpleName())
                                .code(biddingReport.getBiddingPackageCode())
                                .name(StaticContextAccessor.getBean(BiddingPackageService.class).getBiddingPackageNameByCode(companyId, biddingReport.getBiddingPackageCode()))
                                .build()
                        )
                        .requireDone(com.xdp.utils.constant.Constants.REQUIRE_ALL)
                        .masterUid(biddingReport.getCreateBy())
                        .title("Trình ký Báo cáo thẩm định Đánh giá HSĐXKT")
                        .involve(List.of(biddingReport.getCreateBy()))
                        .build();


                CheckListCompleteAndCreateCommand checkListCompleteAndCreateCommand = CheckListCompleteAndCreateCommand.builder()
                        .completeCommand(completeCheckListDto)
                        .createCommand(createCheckListDto)
                        .build();

                applicationEventPublisher.publishEvent(new AsyncCompleteAndCreateCheckListEvent(this, companyId, 0, null, checkListCompleteAndCreateCommand));

            }
        }

        if (biddingReport.getType().equals("EVALUATE_TECHNICAL_REPORT")) {
            CheckListCompleteCommand completeCheckListDto = CheckListCompleteCommand.builder()
                    .type(CheckListTypeEnum.CHECK_LIST_TYPE_250.getValue())
                    .refType(BidsOpenReport.class.getSimpleName())
                    .refId(biddingReport.getBiddingPackageCode())
                    .state(ObjectAssignStateEnum.COMPLETED.getValue())
                    .userId(biddingReport.getCreateBy())
                    .hardComplete(com.xdp.utils.constant.Constants.FORCE_UPDATE)
                    .build();
            CheckListCreateCommand createCheckListDto = new CheckListCreateCommand();

            createCheckListDto = CheckListCreateCommand.builder()
                    .biddingPackageCode(biddingReport.getBiddingPackageCode())
                    .type(CheckListTypeEnum.CHECK_LIST_TYPE_260.getValue())
                    .refType(EvaluationDocument.class.getSimpleName())
                    .refId(biddingReport.getBiddingPackageCode())
                    .payload(CheckListPayloadDto.builder()
                            .type(BiddingPackage.class.getSimpleName())
                            .code(biddingReport.getBiddingPackageCode())
                            .name(StaticContextAccessor.getBean(BiddingPackageService.class).getBiddingPackageNameByCode(companyId, biddingReport.getBiddingPackageCode()))
                            .build()
                    )
                    .requireDone(com.xdp.utils.constant.Constants.REQUIRE_ALL)
                    .masterUid(biddingReport.getCreateBy())
                    .title("2 túi:+ Đánh giá tổng hợp /+ Tạo Báo cáo đánh giá HSĐXKT")
                    .involve(List.of(biddingReport.getCreateBy()))
                    .build();


            CheckListCompleteAndCreateCommand checkListCompleteAndCreateCommand = CheckListCompleteAndCreateCommand.builder()
                    .completeCommand(completeCheckListDto)
                    .createCommand(createCheckListDto)
                    .build();

            applicationEventPublisher.publishEvent(new AsyncCompleteAndCreateCheckListEvent(this, companyId, 0, null, checkListCompleteAndCreateCommand));
        }


        return MapperUtils.map(report, DocumentAppraisalReportDto.class);
    }

    @Transactional
    public DocumentAppraisalReportDto update(Long companyId, String actorId, Long documentAppraisalReportId,
                                             DaReportCreateUpdateCommand command) throws JsonProcessingException {
        Optional<DocumentAppraisalReport> documentAppraisalReportOptional =
                daReportRepository.findByCompanyIdAndIdAndStatus
                        (companyId, documentAppraisalReportId, Constants.ENTITY_ACTIVE);
        if (documentAppraisalReportOptional.isEmpty()) {
            throw new BusinessException("appraisal_report_not_found");
        }
//        TODO migrated to JsonUtils (Jackson)
//        TODO set value by type
        DocumentAppraisalReport documentAppraisalReport = documentAppraisalReportOptional.get();
        if (!CompareUtil.compare(documentAppraisalReport.getBiddingPackageCode(), command.getBiddingPackageCode())) {
            boolean isExists = daReportRepository.existsByCompanyIdAndBiddingPackageCodeAndDarStateNotAndStatusAndType
                    (companyId, command.getBiddingPackageCode(), BiddingReportStateEnum.CANCELED.getValue(),
                            Constants.ENTITY_ACTIVE, command.getType());
            if (isExists) {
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
        documentAppraisalReport.setModifiedDate(Instant.now());
        documentAppraisalReport.setBidDiffOpinionComment(command.getBidDiffOpinionComment());
        documentAppraisalReport.setBidDiffAppraisalComment(command.getBidDiffAppraisalComment());
        documentAppraisalReport.setExpertDiffOpinionComment(command.getExpertDiffOpinionComment());
        documentAppraisalReport.setExpertDiffAppraisalComment(command.getExpertDiffAppraisalComment());
        documentAppraisalReport.setComment(command.getComment());
        documentAppraisalReport.setAppraisalTeamPropose(command.getAppraisalTeamPropose());
        documentAppraisalReport.setUpdateBy(actorId);
        documentAppraisalReport.setReportNumber(command.getReportNumber());
        documentAppraisalReport.setReportDate(command.getReportDate());
        documentAppraisalReport.setWinningValue(command.getWinningValue());
        documentAppraisalReport.setNote(command.getNote());
        if (command.getBaseInfoLegalInfo() != null) {
            documentAppraisalReport.setBaseInfoLegalInfo(convertObject(command.getBaseInfoLegalInfo()));
        }
        if (command.getGeneralDecisionLegalInfo() != null) {
            documentAppraisalReport.setGeneralDecisionLegalInfo(convertObject(command.getGeneralDecisionLegalInfo()));
        }
        if (command.getBidSolicitorPropose() != null) {
            documentAppraisalReport.setBidSolicitorPropose(convertObject(command.getBidSolicitorPropose()));
        }
        if (command.getAppraisalTeamNo() != null) {
            documentAppraisalReport.setAppraisalTeamNo(convertObject(command.getAppraisalTeamNo()));
        }
        if (command.getTechProEvaluationReport() != null) {
            documentAppraisalReport.setTechProEvaluationReport(convertObject(command.getTechProEvaluationReport()));
        }
        if (command.getFinanceProposalReport() != null) {
            documentAppraisalReport.setFinanceProposalReport(convertObject(command.getFinanceProposalReport()));
        }
        if (command.getProposeContractor() != null) {
            documentAppraisalReport.setProposeContractor(convertObject(command.getProposeContractor()));
        }
        DocumentAppraisalReport savedReport = daReportRepository.save(documentAppraisalReport);

        //        create appraisal content, appraisal content detail
        try {
            appraisalContentService.createOrUpdate(companyId, actorId, documentAppraisalReport.getId()+"",
                    command.getAppraisalContents(), Constants.CMD_UPDATE);
        } catch (JsonProcessingException exception) {
            throw new BusinessException("Error convert json: " + exception.getMessage());
        }

        return MapperUtils.map(savedReport, DocumentAppraisalReportDto.class);
    }

    //@Transactional(readOnly = true)
    public DocumentAppraisalReportDto findOne(Long companyId, String actorId, Long documentAppraisalReportId) {
        Optional<DocumentAppraisalReport> documentAppraisalReportOptional =
                daReportRepository.findByCompanyIdAndIdAndStatus
                        (companyId, documentAppraisalReportId, Constants.ENTITY_ACTIVE);
        if (documentAppraisalReportOptional.isEmpty()) {
            throw new BusinessException("appraisal_report_not_found");
        }
        DocumentAppraisalReport documentAppraisalReport = documentAppraisalReportOptional.get();
        DocumentAppraisalReportDto dto = MapperUtils.map(documentAppraisalReport, DocumentAppraisalReportDto.class);
        List<AppraisalContentDto> appraisalContentDtos = appraisalContentService.findByDocumentAppraisalReport
                (companyId, documentAppraisalReportId+"");
        dto.setAppraisalContents(appraisalContentDtos);
        dto.buildConfigWorkflow();
        return dto;
    }

    @Transactional
    public DocumentAppraisalReport changeState(Long companyId, String actorId,
                                               Long documentAppraisalReportId, DaReportStateCommand command) {
        Optional<DocumentAppraisalReport> documentAppraisalReportOptional =
                daReportRepository.findByCompanyIdAndIdAndStatus
                        (companyId, documentAppraisalReportId, Constants.ENTITY_ACTIVE);
        if (documentAppraisalReportOptional.isEmpty()) {
            throw new BusinessException("appraisal_report_not_found");
        }
        DocumentAppraisalReport documentAppraisalReport = documentAppraisalReportOptional.get();
        documentAppraisalReport.setState(command.getNextState());
        documentAppraisalReport.setAppraisalTeamNo(actorId);
        documentAppraisalReport.setModifiedDate(Instant.now());

        if (command.getNextState().equals("PENDING")) {
            if (documentAppraisalReport.getType().equals("APPRAISAL_TECH_PROPOSAL")) {
                CheckListCompleteCommand completeCheckListDto = CheckListCompleteCommand.builder()
                        .type(CheckListTypeEnum.CHECK_LIST_TYPE_280.getValue())
                        .refType(DocumentAppraisalReport.class.getSimpleName())
                        .refId(documentAppraisalReport.getBiddingPackageCode())
                        .state(ObjectAssignStateEnum.IN_PROGRESS.getValue())
                        .userId(documentAppraisalReport.getCreateBy())
                        .hardComplete(com.xdp.utils.constant.Constants.FORCE_UPDATE)
                        .build();
                applicationEventPublisher.publishEvent(new AsyncUpdateCheckListEvent(this, companyId, 0, null, completeCheckListDto));
            } else if (documentAppraisalReport.getType().equals("EVALUATE_BRIEF_REPORT")) {
                CheckListCompleteCommand completeCheckListDto = CheckListCompleteCommand.builder()
                        .type(CheckListTypeEnum.CHECK_LIST_TYPE_410.getValue())
                        .refType(DocumentAppraisalReport.class.getSimpleName())
                        .refId(documentAppraisalReport.getBiddingPackageCode())
                        .state(ObjectAssignStateEnum.IN_PROGRESS.getValue())
                        .userId(documentAppraisalReport.getCreateBy())
                        .hardComplete(com.xdp.utils.constant.Constants.FORCE_UPDATE)
                        .build();
                applicationEventPublisher.publishEvent(new AsyncUpdateCheckListEvent(this, companyId, 0, null, completeCheckListDto));
            }
        }
        if (command.getNextState().equals("APPROVED")) {
            if (documentAppraisalReport.getType().equals("APPRAISAL_TECH_PROPOSAL")) {
                // Check list
                CheckListCompleteCommand completeCheckListDto = CheckListCompleteCommand.builder()
                        .type(CheckListTypeEnum.CHECK_LIST_TYPE_280.getValue())
                        .refType(DocumentAppraisalReport.class.getSimpleName())
                        .refId(documentAppraisalReport.getBiddingPackageCode())
                        .state(ObjectAssignStateEnum.COMPLETED.getValue())
                        .userId(documentAppraisalReport.getCreateBy())
                        .hardComplete(com.xdp.utils.constant.Constants.FORCE_UPDATE)
                        .build();
                CheckListCreateCommand createCheckListDto = new CheckListCreateCommand();

                createCheckListDto = CheckListCreateCommand.builder()
                        .biddingPackageCode(documentAppraisalReport.getBiddingPackageCode())
                        .type(CheckListTypeEnum.CHECK_LIST_TYPE_290.getValue())
                        .refType(DocumentAppraisalReport.class.getSimpleName())
                        .refId(documentAppraisalReport.getBiddingPackageCode())
                        .payload(CheckListPayloadDto.builder()
                                .type(BiddingPackage.class.getSimpleName())
                                .code(documentAppraisalReport.getBiddingPackageCode())
                                .name(StaticContextAccessor.getBean(BiddingPackageService.class).getBiddingPackageNameByCode(companyId, documentAppraisalReport.getBiddingPackageCode()))
                                .build()
                        )
                        .requireDone(com.xdp.utils.constant.Constants.REQUIRE_ALL)
                        .masterUid(documentAppraisalReport.getCreateBy())
                        .title("Trình ký Báo cáo thẩm định Đánh giá HSĐXKT")
                        .involve(List.of(documentAppraisalReport.getCreateBy()))
                        .build();


                CheckListCompleteAndCreateCommand checkListCompleteAndCreateCommand = CheckListCompleteAndCreateCommand.builder()
                        .completeCommand(completeCheckListDto)
                        .createCommand(createCheckListDto)
                        .build();

                applicationEventPublisher.publishEvent(new AsyncCompleteAndCreateCheckListEvent(this, companyId, 0, null, checkListCompleteAndCreateCommand));
            } else if (documentAppraisalReport.getType().equals("EVALUATE_BRIEF_REPORT")) {
                // Check list
                CheckListCompleteCommand completeCheckListDto = CheckListCompleteCommand.builder()
                        .type(CheckListTypeEnum.CHECK_LIST_TYPE_410.getValue())
                        .refType(DocumentAppraisalReport.class.getSimpleName())
                        .refId(documentAppraisalReport.getBiddingPackageCode())
                        .state(ObjectAssignStateEnum.COMPLETED.getValue())
                        .userId(documentAppraisalReport.getCreateBy())
                        .hardComplete(com.xdp.utils.constant.Constants.FORCE_UPDATE)
                        .build();
                CheckListCreateCommand createCheckListDto = new CheckListCreateCommand();

                createCheckListDto = CheckListCreateCommand.builder()
                        .biddingPackageCode(documentAppraisalReport.getBiddingPackageCode())
                        .type(CheckListTypeEnum.CHECK_LIST_TYPE_420.getValue())
                        .refType(BidsOpenReport.class.getSimpleName())
                        .refId(documentAppraisalReport.getBiddingPackageCode())
                        .payload(CheckListPayloadDto.builder()
                                .type(BiddingPackage.class.getSimpleName())
                                .code(documentAppraisalReport.getBiddingPackageCode())
                                .name(StaticContextAccessor.getBean(BiddingPackageService.class).getBiddingPackageNameByCode(companyId, documentAppraisalReport.getBiddingPackageCode()))
                                .build()
                        )
                        .requireDone(com.xdp.utils.constant.Constants.REQUIRE_ALL)
                        .masterUid(documentAppraisalReport.getCreateBy())
                        .title("Trình ký Báo cáo thẩm định Đánh giá HSĐXKT")
                        .involve(List.of(documentAppraisalReport.getCreateBy()))
                        .build();


                CheckListCompleteAndCreateCommand checkListCompleteAndCreateCommand = CheckListCompleteAndCreateCommand.builder()
                        .completeCommand(completeCheckListDto)
                        .createCommand(createCheckListDto)
                        .build();

                applicationEventPublisher.publishEvent(new AsyncCompleteAndCreateCheckListEvent(this, companyId, 0, null, checkListCompleteAndCreateCommand));
            }

        }
        HashMap<String, Object> changeCmd = new HashMap<>() {{
            put("refType", DocumentAppraisalReport.class.getSimpleName());
            put("refId", documentAppraisalReport.getId());
            put("state", documentAppraisalReport.getState());
            put("executedPerson", documentAppraisalReport.getCreateBy());
            put("executedAt", Instant.now());
            put("reason", Instant.now());
        }};
        applicationEventPublisher.publishEvent(new AsyncChangeStateEvent(this, companyId, 0, "AsyncChangeStateEvent", changeCmd));

        DocumentAppraisalReport saved = daReportRepository.save(documentAppraisalReport);
        if ("APPROVED".equals(command.getNextState())) {
            // Thẩm định KQLCNT được duyệt ⇒ ngân hàng giá: nhà thầu trúng thành giá chọn thầu (chạy sau commit)
            priceBankSyncService.onAppraisalReportApproved(companyId, saved);
        }
        return saved;
    }

    @Transactional
    public void cancelByBiddingPackage(Long companyId, String actorId,
                                       String biddingPackageCode, DaReportStateCommand command, String task) {
        List<DocumentAppraisalReport> documentAppraisalReports =
                daReportRepository.findByCompanyIdAndBiddingPackageCodeAndStatusAndDarStateNot
                        (companyId, biddingPackageCode, Constants.ENTITY_ACTIVE, BiddingDecisionNoteStateEnum.CANCELED.getValue());
        Instant now = Instant.now();
        for (DocumentAppraisalReport item : documentAppraisalReports) {
            item.setState(command.getNextState());
            item.setAppraisalTeamNo(actorId);
            item.setModifiedDate(now);
            item.setTask(task);
        }
        daReportRepository.saveAll(documentAppraisalReports);
    }


    //@Transactional(readOnly = true)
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
        if (StringUtils.isEmpty(query)) {
            query = "#";
        }
        if (state == null || state.isEmpty()) {
            state = null;
        }
        if (biddingPackageCode == null || biddingPackageCode.isEmpty()) {
            biddingPackageCode = null;
        }
        if (biddingType == null || biddingType.isEmpty()) {
            biddingType = null;
        }
        if (vendorSelectionMethod == null || vendorSelectionMethod.isEmpty()) {
            vendorSelectionMethod = null;
        }
        if (contractType == null || contractType.isEmpty()) {
            contractType = null;
        }
        if (type == null || type.isEmpty()) {
            type = null;
        }

        PermissionResultDto perm = permissionService.checkPermission(companyId, userId, BiddingReport.class.getSimpleName());

        // Không lọc theo ngày tạo: fromEmpty / toEmpty = 1. Truyền null thì điều kiện
        // "(:fromEmpty = 1 or dar.createDate >= :from)" thành NULL và loại mọi bản ghi
        paged = daReportRepository.filter(
                companyId, query, biddingPackageCode, state, type, vendorSelectionMethod,
                biddingType, contractType, null, 1, null, 1,
                perm.getFull(), perm.getAllowItems(), perm.getGroups(), perm.getFollow(), perm.getOrg(),
                perm.getBiddingPackages(),
                pageable);
        dto = MapperUtils.map(paged.getContent(), DaReportShortlistDto.class);

        for (int i = 0; i < dto.size(); i++) {
            DocumentAppraisalReport e = paged.getContent().get(i);
            DaReportShortlistDto d = dto.get(i);

            d.setCreatedDate(e.getCreateDate());
            d.setCreatedBy(e.getCreateBy());
        }

        return new PageImpl<>(dto, pageable, paged.getTotalElements());
    }

    private void validateDecision(List<DecisionCommand> decisions) {
        ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
        Validator validator = factory.getValidator();
        if (decisions != null) {
            for (DecisionCommand letter : decisions) {
                Set<ConstraintViolation<DecisionCommand>> violations = validator.validate(letter);
                if (violations.size() > 0) throw new BusinessException(ValidationCode.decision_data_error);
            }
        }
    }

    //apply for convert json object to json string
    private String convertObject(Object object) {
        try {
            if (object == null) {
                return null;
            }
            return objectMapper.writeValueAsString(object);
        } catch (JsonProcessingException exception) {
            LOGGER.error("error convert json " + exception.getMessage());
            return null;
        }
    }

    public void handleEOffice(Long companyId, Long id, EOStateEnum state, String reason) {
        DocumentAppraisalReport documentAppraisalReport = daReportRepository.findById(id)
                .orElseThrow(() -> new BusinessException(ValidationCode.not_found));

        String nexState = null;
        if (state == EOStateEnum.APPROVED) {
            nexState = BiddingDecisionNoteStateEnum.APPROVED.getValue();

        } else if (state == EOStateEnum.REJECTED) {
            nexState = BiddingDecisionNoteStateEnum.CANCELED.getValue();

        } else if (state == EOStateEnum.CANCELED) {
            nexState = BiddingDecisionNoteStateEnum.CANCELED.getValue();

        } else if (state == EOStateEnum.SIGNING) {
            nexState = BiddingDecisionNoteStateEnum.PENDING.getValue();

        } else if (state == EOStateEnum.RETURNED) {
            nexState = BiddingDecisionNoteStateEnum.REJECTED.getValue();

        } else if (state == EOStateEnum.DRAFT) {
            nexState = BiddingDecisionNoteStateEnum.RECALL.getValue();

        } else {
            // nexState = null;
        }
        if (nexState != null) {
            DaReportStateCommand newState = DaReportStateCommand.builder()
                    .nextState(nexState).reason(reason).build();
            changeState(companyId, null, documentAppraisalReport.getId(), newState);
        }
    }

    public void syncWaiting( Long cid , String uid , Map<String , Object> req) {
        syncStage(cid , uid , ProcurementPlanStateEnum.PENDING.getValue() , req); // 2 chờ phê duyệt
    }

    public void syncReject( Long cid , String uid , Map<String , Object> req) {
        syncStage(cid , uid , ProcurementPlanStateEnum.REJECT.getValue(), req); // từ chối
    }

    public void syncApprove( Long cid , String uid , Map<String , Object> req) {
        syncStage(cid , uid , ProcurementPlanStateEnum.APPROVED.getValue() , req); // 3 phê duyệt
    }

    public void syncCancel( Long cid , String uid , Map<String , Object> req) {
        syncStage(cid , uid , Constants.CANCELED , req); // 3 phê duyệt
    }

    public void syncNew( Long cid , String uid , Map<String , Object> req) {
        syncStage(cid , uid , Constants.NEW , req); // 3 phê duyệt
    }

    public void syncStage(Long cid , String uid , String stage , Map<String , Object> req) {
        if(req.get("rootId") == null){
            throw new BusinessException("RootId không tồn tại");
        }
        var pr = daReportRepository.findByCompanyIdAndStatusAndId(cid, com.xdp.lib.utils.Constants.ENTITY_ACTIVE, Long.parseLong(req.get("rootId").toString())).orElse(new DocumentAppraisalReport());
        if(pr.isNew()){
            throw new BusinessException("Không tìm thấy yêu cầu");
        }
        pr.setDarState(stage);
        daReportRepository.save(pr);
        if (ProcurementPlanStateEnum.APPROVED.getValue().equals(stage)) {
            // Thẩm định KQLCNT được duyệt ⇒ ngân hàng giá: nhà thầu trúng thành giá chọn thầu (lỗi chỉ ghi log)
            priceBankSyncService.onAppraisalReportApproved(cid, pr);
        }
    }

    public void checkLogError(String data , String error) {
        var dataProcess = new DataProcessAutoCall();
        dataProcess.setData(data);
        dataProcess.setError(error);
        dataProcessAutoCallRepo.save(dataProcess);
    }
}
