package com.xdp.service;

import com.google.gson.Gson;
import com.xdp.command.*;
import com.xdp.dto.BiddingReportDto;
import com.xdp.dto.BiddingReportListDto;
import com.xdp.dto.CheckListPayloadDto;
import com.xdp.dto.PermissionResultDto;
import com.xdp.ebiddinglib.utils.enums.VendorSelectionMethodEnum;
import com.xdp.event.AsyncChangeStateEvent;
import com.xdp.event.AsyncCompleteAndCreateCheckListEvent;
import com.xdp.lib.exceptions.BusinessException;
import com.xdp.lib.service.BaseService;
import com.xdp.lib.utils.Constants;

import com.xdp.lib.utils.MapperUtils;
import com.xdp.lib.utils.StaticContextAccessor;
import com.xdp.model.*;
import com.xdp.repository.BiddingPackageRepository;
import com.xdp.repository.BiddingReportRepository;
import com.xdp.repository.DataProcessAutoCallRepo;
import com.xdp.utils.constant.BusinessCode;
import com.xdp.utils.constant.ValidationCode;
import com.xdp.utils.enums.*;
import com.xdp.workflow.sdk.service.WorkflowService;
import org.apache.commons.lang.StringUtils;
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

@Service
public class BiddingReportService extends BaseService<BiddingReport, Long, BiddingReportRepository> {

    final HashMap<String, String> CODE_PREFIX = new HashMap<String, String>() {{
        put("EVALUATE_TECHNICAL_REPORT", "BCHSĐXKT_");
        put("EVALUATE_FINANCIAL_REPORT", "BCHSĐXTC_");
        put("EVALUATE_ADJUST_QUOTATION_BRIEF_REPORT", "BCĐGHSCLG_");
        put("EVALUATE_BRIEF_REPORT", "BCHSDT_");
        put("SHORT_TENDER_REPORT", "BCKQCDT_");
    }};
    private final BiddingPackageService biddingPackageService;
    private final BiddingPackageRepository biddingPackageRepository;
    private final PermissionService permissionService;
    private final ApplicationEventPublisher applicationEventPublisher;
    private final PolicyAndDeployService policyAndDeployService;
    private final WorkflowService workflowService;
    private final DataProcessAutoCallRepo dataProcessAutoCallRepo;

    public BiddingReportService(BiddingReportRepository repository, BiddingPackageService biddingPackageService, BiddingPackageRepository biddingPackageRepository, PermissionService permissionService, ApplicationEventPublisher applicationEventPublisher, PolicyAndDeployService policyAndDeployService, WorkflowService workflowService, DataProcessAutoCallRepo dataProcessAutoCallRepo) {
        super(repository);
        this.biddingPackageService = biddingPackageService;
        this.biddingPackageRepository = biddingPackageRepository;
        this.permissionService = permissionService;
        this.applicationEventPublisher = applicationEventPublisher;
        this.policyAndDeployService = policyAndDeployService;
        this.workflowService = workflowService;
        this.dataProcessAutoCallRepo = dataProcessAutoCallRepo;
    }

    //@Transactional(readOnly = true)
    public Page<BiddingReportListDto> filter(Long companyId, String userId, String query,
                                             List<String> biddingPackageCode,
                                             List<String> state,
                                             List<String> biddingType,
                                             List<String> vendorSelectionMethod,
                                             List<String> contractType,
                                             List<String> type,
                                             Pageable pageable) throws ParseException {
        Page<BiddingReport> paged;
        List<BiddingReportListDto> dto;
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

        paged = repository.filter(
                companyId, query, biddingPackageCode, state, type, vendorSelectionMethod,
                biddingType, contractType, null, null,
                perm.getFull(), perm.getAllowItems(), perm.getGroups(), perm.getFollow(), perm.getOrg(),
                pageable);
        dto = MapperUtils.map(paged.getContent(), BiddingReportListDto.class);
        return new PageImpl<>(dto, pageable, paged.getTotalElements());
    }

    private void validateLetter(List<DecisionCommand> letters) {
        ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
        Validator validator = factory.getValidator();
        if (letters != null) {
            for (DecisionCommand letter : letters) {
                Set<ConstraintViolation<DecisionCommand>> violations = validator.validate(letter);
                if (violations.size() > 0) throw new BusinessException(ValidationCode.decision_data_error);
            }
        }
    }

    private String genericCode(Long companyId, String type) {
        BiddingReport biddingReport = repository.findTopByCompanyIdAndTypeAndStatusOrderByCreateDateDesc(companyId, type, Constants.ENTITY_ACTIVE);
        Integer numb = 1;
        if (biddingReport != null && biddingReport.getCode() != null) {
            numb = Integer.valueOf(biddingReport.getCode().split("_")[1]);
            numb += 1;
        }
        return String.format("%s%03d", CODE_PREFIX.get(type), numb);
    }

    @Transactional
    public BiddingReportDto create(Long companyId, String actorId, BiddingReportCommand command) throws Exception {
        BiddingReport biddingReport = MapperUtils.map(command, BiddingReport.class);

        if (biddingReport.getId() != null) {
            // check last
            List<String> canceledIds = repository.getIdByCompanyIdAndBiddingPackageCodeAndTypeAndBrStateInAndStatus(
                    companyId, biddingReport.getBiddingPackageCode(), biddingReport.getType(),
                    List.of(BiddingReportStateEnum.CANCELED.getValue(), BiddingReportStateEnum.CANCELED_USER.getValue()), Constants.ENTITY_ACTIVE);
            if (!canceledIds.isEmpty()) {
                if (canceledIds.get(0) == biddingReport.getId() + "") {
                    throw new BusinessException(BusinessCode.only_allow_copy_last_cancel_entity);
                }
            }
        }

        List<String> states = List.of(
                BiddingReportStateEnum.NEW.getValue(),
                BiddingReportStateEnum.PENDING.getValue(),
                BiddingReportStateEnum.APPROVED.getValue(),
                BiddingReportStateEnum.RECALL.getValue());
        Boolean exist = repository.existsByCompanyIdAndBiddingPackageCodeAndTypeAndBrStateInAndStatus(
                companyId, biddingReport.getBiddingPackageCode(), biddingReport.getType(), states, Constants.ENTITY_ACTIVE);
        if (exist) {
            throw new BusinessException(BusinessCode.cannot_create_report_same_type);
        }

        biddingReport.setDecisions(new Gson().toJson(command.getDecisions()));
        biddingReport.setState(BiddingReportStateEnum.NEW.getValue());
        biddingReport.setBrState(BiddingReportStateEnum.NEW.getValue());
        biddingReport.setCompanyId(companyId);
        biddingReport.setCreateBy(actorId);
        biddingReport.setUpdateBy(actorId);

        biddingReport.setCode(genericCode(companyId, command.getType()));

//        TODO set value of propose by type
        if (command.getPropose() != null) {
            if (command.getPropose() instanceof String) {
                biddingReport.setPropose(command.getPropose().toString());
            } else {
                BiddingReportProposeCommand[] proposes = MapperUtils.map(command.getPropose(), BiddingReportProposeCommand[].class);
                biddingReport.setPropose(new Gson().toJson(proposes));
            }
        }

        if (List.of(BiddingReportTypeEnum.EVALUATE_FINANCIAL_REPORT.getValue(), BiddingReportTypeEnum.EVALUATE_BRIEF_REPORT.getValue()
        ,BiddingReportTypeEnum.SHORT_TENDER_REPORT.getValue()).contains(command.getType())) {
            biddingReport.setNegotiateContract(new Gson().toJson(command.getNegotiateContract()));
        }

        if (Objects.equals(command.getType(), BiddingReportTypeEnum.EVALUATE_ADJUST_QUOTATION_BRIEF_REPORT.getValue())) {
            validateLetter(command.getLetters());
            biddingReport.setLetters(new Gson().toJson(command.getLetters()));
            biddingReport.setNegotiateContract(new Gson().toJson(command.getNegotiateContract()));
        }

        if (command.getEvaluationResult() != null) {
            biddingReport.setEvaluationResult(new Gson().toJson(command.getEvaluationResult()));
        }
        BiddingReport ncr = (BiddingReport) workflowService.startRequest(biddingReport, companyId, actorId, BiddingReport.class.getSimpleName(), "bidding_report_v2", biddingReport.getBiddingPackageName(), "vi");

        biddingReport = repository.save(biddingReport);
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
        return MapperUtils.map(biddingReport, BiddingReportDto.class);
    }

    @Transactional
    public BiddingReportDto update(Long companyId, String actorId, Long id, BiddingReportCommand command) {
        BiddingReport biddingReport = repository.findById(id).orElseThrow(() -> new BusinessException(ValidationCode.not_found));

        biddingReport.setDecisions(new Gson().toJson(command.getDecisions()));
        biddingReport.setReason(command.getReason());
        biddingReport.setAdditionalContent(command.getAdditionalContent());
        biddingReport.setReportNumber(command.getReportNumber());
        biddingReport.setEvaluationMethods(command.getEvaluationMethods());
        biddingReport.setSupplement(command.getSupplement());
        biddingReport.setCodeTBMT(command.getCodeTBMT());

        if (command.getPropose() != null) {
            if (command.getPropose() instanceof String) {
                biddingReport.setPropose(command.getPropose().toString());
            } else {
                BiddingReportProposeCommand[] proposes = MapperUtils.map(command.getPropose(), BiddingReportProposeCommand[].class);
                biddingReport.setPropose(new Gson().toJson(proposes));
            }
        }

        if (List.of(BiddingReportTypeEnum.EVALUATE_FINANCIAL_REPORT.getValue(), BiddingReportTypeEnum.EVALUATE_BRIEF_REPORT.getValue()).contains(command.getType())) {
            biddingReport.setNegotiateContract(new Gson().toJson(command.getNegotiateContract()));
        }

        if (Objects.equals(command.getType(), BiddingReportTypeEnum.EVALUATE_ADJUST_QUOTATION_BRIEF_REPORT.getValue())) {
            validateLetter(command.getLetters());
            biddingReport.setLetters(new Gson().toJson(command.getLetters()));
            biddingReport.setNegotiateContract(new Gson().toJson(command.getNegotiateContract()));
        }

        if (command.getEvaluationResult() != null) {
            biddingReport.setEvaluationResult(new Gson().toJson(command.getEvaluationResult()));
        }

        biddingReport = repository.save(biddingReport);

        return MapperUtils.map(biddingReport, BiddingReportDto.class);
    }

    @Transactional
    public BiddingReportDto detail(Long companyId, String actorId, Long id) {
        BiddingReport biddingReport = repository.findById(id).orElseThrow(() -> new BusinessException(ValidationCode.not_found));

        return MapperUtils.map(biddingReport, BiddingReportDto.class);
    }

    @Transactional
    public BiddingReport changeState(Long companyId, String actorId, Long id, String state) {
        BiddingReport biddingReport = repository.findById(id).orElseThrow(() -> new BusinessException(ValidationCode.not_found));
        //@@@FIXME: check state
        biddingReport.setState(state);
        biddingReport.setBrState(state);
        BiddingReport newBiddingReport = repository.save(biddingReport);
        Optional<BiddingPackage> biddingPackageOptional = biddingPackageRepository.findByCodeAndStatus(newBiddingReport.getBiddingPackageCode(), Constants.ENTITY_ACTIVE);
        if (biddingPackageOptional.isPresent()) {
            if (state.equals("CONFIRM")) {
                if (biddingReport.getType().equals("EVALUATE_FINANCIAL_REPORT")) {
                    // Check list
                    CheckListCompleteCommand completeCheckListDto = CheckListCompleteCommand.builder()
                            .type(Objects.equals(biddingPackageOptional.get().getOverCostEstimate(), "UNDER_ESTIMATE_COST")
                                    ? CheckListTypeEnum.CHECK_LIST_TYPE_370.getValue() : CheckListTypeEnum.CHECK_LIST_TYPE_440.getValue())
                            .refType(BiddingReport.class.getSimpleName())
                            .refId(biddingReport.getBiddingPackageCode())
                            .state(ObjectAssignStateEnum.COMPLETED.getValue())
                            .userId(biddingReport.getCreateBy())
                            .hardComplete(com.xdp.utils.constant.Constants.FORCE_UPDATE)
                            .build();
                    CheckListCreateCommand createCheckListDto = new CheckListCreateCommand();
                    if (policyAndDeployService.checkAppraisal(biddingReport.getBiddingPackageCode())) {
                        createCheckListDto = CheckListCreateCommand.builder()
                                .biddingPackageCode(biddingReport.getBiddingPackageCode())
                                .type(Objects.equals(biddingPackageOptional.get().getOverCostEstimate(), "UNDER_ESTIMATE_COST")
                                        ? CheckListTypeEnum.CHECK_LIST_TYPE_400.getValue() : CheckListTypeEnum.CHECK_LIST_TYPE_440_X.getValue())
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
                                .title("Trình ký TT/QĐ KQ Đánh giá kỹ thuật")
                                .involve(List.of(biddingReport.getCreateBy()))
                                .build();
                    }


                    CheckListCompleteAndCreateCommand checkListCompleteAndCreateCommand = CheckListCompleteAndCreateCommand.builder()
                            .completeCommand(completeCheckListDto)
                            .createCommand(createCheckListDto)
                            .build();

                    applicationEventPublisher.publishEvent(new AsyncCompleteAndCreateCheckListEvent(this, companyId, 0, null, checkListCompleteAndCreateCommand));
                } else if (biddingReport.getType().equals("EVALUATE_BRIEF_REPORT")) {

                    CheckListCompleteCommand completeCheckListDto = CheckListCompleteCommand.builder()
                            .type(Objects.equals(biddingPackageOptional.get().getOverCostEstimate(), "UNDER_ESTIMATE_COST")
                                    ? CheckListTypeEnum.CHECK_LIST_TYPE_360.getValue() : CheckListTypeEnum.CHECK_LIST_TYPE_430.getValue())
                            .refType(BiddingReport.class.getSimpleName())
                            .refId(biddingReport.getBiddingPackageCode())
                            .state(ObjectAssignStateEnum.COMPLETED.getValue())
                            .userId(biddingReport.getCreateBy())
                            .hardComplete(com.xdp.utils.constant.Constants.FORCE_UPDATE)
                            .build();
                    CheckListCreateCommand createCheckListDto = new CheckListCreateCommand();
                    if (policyAndDeployService.checkAppraisal(biddingReport.getBiddingPackageCode())) {
                        createCheckListDto = CheckListCreateCommand.builder()
                                .biddingPackageCode(biddingReport.getBiddingPackageCode())
                                .type(Objects.equals(biddingPackageOptional.get().getOverCostEstimate(), "UNDER_ESTIMATE_COST")
                                        ? CheckListTypeEnum.CHECK_LIST_TYPE_400.getValue() : CheckListTypeEnum.CHECK_LIST_TYPE_430_X.getValue())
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
                                .title("Trình ký TT/QĐ KQ Đánh giá kỹ thuật")
                                .involve(List.of(biddingReport.getCreateBy()))
                                .build();
                    }

                    CheckListCompleteAndCreateCommand checkListCompleteAndCreateCommand = CheckListCompleteAndCreateCommand.builder()
                            .completeCommand(completeCheckListDto)
                            .createCommand(createCheckListDto)
                            .build();
                    applicationEventPublisher.publishEvent(new AsyncCompleteAndCreateCheckListEvent(this, companyId, 0, null, checkListCompleteAndCreateCommand));
                }
            }
        }

        HashMap<String, Object> changeCmd = new HashMap<>() {{
            put("refType", BiddingReport.class.getSimpleName());
            put("refId", id);
            put("state", state);
            put("executedPerson", biddingReport.getCreateBy());
            put("executedAt", new Timestamp((new Date()).getTime()));
        }};
        applicationEventPublisher.publishEvent(new AsyncChangeStateEvent(this, companyId, 0, "AsyncChangeStateEvent", changeCmd));

        return biddingReport;
    }

    public void handleEOffice(Long companyId, Long id, EOStateEnum state, String reason) {
        BiddingReport biddingReport = repository.findById(id).orElseThrow(() -> new BusinessException(ValidationCode.not_found));

        String nexState = null;
        if (state == EOStateEnum.APPROVED) {
            nexState = BiddingReportStateEnum.APPROVED.getValue();

        } else if (state == EOStateEnum.REJECTED) {
            nexState = BiddingReportStateEnum.CANCELED.getValue();

        } else if (state == EOStateEnum.CANCELED) {
            nexState = BiddingReportStateEnum.CANCELED.getValue();

        } else if (state == EOStateEnum.SIGNING) {
            nexState = BiddingReportStateEnum.PENDING.getValue();

        } else if (state == EOStateEnum.RETURNED) {
            nexState = BiddingReportStateEnum.REJECTED.getValue();

        } else if (state == EOStateEnum.DRAFT) {
            nexState = BiddingReportStateEnum.RECALL.getValue();

        } else {
            // nexState = null;
        }
        if (nexState != null) {
            changeState(companyId, null, biddingReport.getId(), nexState);
        }
    }

    //@Transactional(readOnly = true)
    public List<BiddingReportDto> getByPackage(Long companyId, String actorId, String biddingPackageCode, String vendorSelectionMethod) {
        List<String> types = new ArrayList<>();
//        String state = BiddingReportStateEnum.APPROVED.getValue();

        if (List.of(VendorSelectionMethodEnum.VSM_ONE_PHASE_ONE_BRIEFCASE.name()
//                VendorSelectionMethodEnum.VSM_TWO_PHASE_ONE_BRIEFCASE.name()
        ).contains(vendorSelectionMethod)) {
            // báo cáo hồ sơ dự thầu
            types.add(BiddingReportTypeEnum.EVALUATE_BRIEF_REPORT.getValue());

        } else {
            // báo cáo hồ sơ tài chính
            types.add(BiddingReportTypeEnum.EVALUATE_TECHNICAL_REPORT.getValue());
            types.add(BiddingReportTypeEnum.EVALUATE_FINANCIAL_REPORT.getValue());

        }
        // @@@FIXME: cần lấy theo trạng thái đã được phê duyệt
        List<BiddingReport> biddingReport = repository.findByBiddingPackageCodeAndTypeInAndStatusOrderByCreateDateDesc(
                biddingPackageCode, types, Constants.ENTITY_ACTIVE);

        return MapperUtils.map(biddingReport, BiddingReportDto.class);
    }

    @Transactional
    public void cancelByBiddingPackage(Long companyId, String actorId, String biddingPackageCode, String vendorSelectionMethod, String task) {
        List<String> types = new ArrayList<>();

        if (List.of(VendorSelectionMethodEnum.VSM_ONE_PHASE_ONE_BRIEFCASE.name()
//                VendorSelectionMethodEnum.VSM_TWO_PHASE_ONE_BRIEFCASE.name()
        ).contains(vendorSelectionMethod)) {
            // báo cáo hồ sơ dự thầu
            types.add(BiddingReportTypeEnum.EVALUATE_BRIEF_REPORT.getValue());

        } else {
            // báo cáo hồ sơ tài chính
            types.add(BiddingReportTypeEnum.EVALUATE_TECHNICAL_REPORT.getValue());
            types.add(BiddingReportTypeEnum.EVALUATE_FINANCIAL_REPORT.getValue());

        }
        List<BiddingReport> biddingReport = repository.findByBiddingPackageCodeAndTypeInAndStatusAndBrStateNot(
                biddingPackageCode, types, Constants.ENTITY_ACTIVE, BiddingReportStateEnum.CANCELED.getValue());
        Date now = Date.from(Instant.now());
        for (BiddingReport item : biddingReport) {
            item.setState(BiddingReportStateEnum.CANCELED.getValue());
            item.setBrState(BiddingReportStateEnum.CANCELED.getValue());
            item.setModifiedDate(now);
            item.setUpdateBy(actorId);
            item.setTask(task);
        }
        repository.saveAll(biddingReport);
    }

    public void syncWaiting(Long cid, String uid, Map<String, Object> req) {
        syncStage(cid, uid, ProcurementPlanStateEnum.PENDING.getValue(), req); // 2 chờ phê duyệt
    }

    public void syncReject(Long cid, String uid, Map<String, Object> req) {
        syncStage(cid, uid, ProcurementPlanStateEnum.REJECT.getValue(), req); // từ chối
    }

    public void syncApprove(Long cid, String uid, Map<String, Object> req) {
        syncStage(cid, uid, ProcurementPlanStateEnum.APPROVED.getValue(), req); // 3 phê duyệt
    }

    public void syncStage(Long cid, String uid, String stage, Map<String, Object> req) {
        if (req.get("processInstanceId") == null) {
            throw new BusinessException("ProcessInstanceId không tồn tại");
        }
        var pr = repository.findByCompanyIdAndStatusAndProcessInstanceId(cid, Constants.ENTITY_ACTIVE, Long.parseLong(req.get("processInstanceId").toString())).orElse(new BiddingReport());
        if (pr.isNew()) {
            throw new BusinessException("Không tìm thấy yêu cầu");
        }

        pr.setBrState(stage);
        repository.save(pr);

        //thay đổi trạng thái gói thầu sau khi phê duyệt dựa theo type bidding_report
        if (com.xdp.utils.constant.Constants.APPROVED.equalsIgnoreCase(stage)) {
            BiddingPackage biddingPackage = biddingPackageRepository.findByCode(pr.getBiddingPackageCode()).orElseThrow(
                    () -> new RuntimeException("Bidding Package not found with code: " + pr.getBiddingPackageCode())
            );
            if(VendorSelectionMethodEnum.VSM_ONE_PHASE_TWO_BRIEFCASE.getValue().equalsIgnoreCase(pr.getVendorSelectionMethod())){
                if (BiddingReportTypeEnum.EVALUATE_TECHNICAL_REPORT.getValue().equalsIgnoreCase(pr.getType())) {
                    biddingPackage.setState(BiddingPackageEnum.PENDING_RESULT_TECH.getValue());
                    biddingPackageRepository.save(biddingPackage);
                }
            }

        }

    }

    public void checkLogError(String data, String error) {
        var dataProcess = new DataProcessAutoCall();
        dataProcess.setData(data);
        dataProcess.setError(error);
        dataProcessAutoCallRepo.save(dataProcess);
    }

    public void syncCancel(Long cid, String uid, Map<String, Object> req) {
        syncStage(cid, uid, com.xdp.utils.constant.Constants.CANCELED, req); // 3 phê duyệt
    }

    public BiddingReport deleteByuuId(Long id) {
        BiddingReport biddingReport = repository.findById(id).orElseThrow(() -> new BusinessException(ValidationCode.not_found));
        biddingReport.setStatus(Constants.ENTITY_INACTIVE);
        return repository.save(biddingReport);
    }

    ;
}
