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
import com.xdp.lib.dto.RequestContext;
import com.xdp.lib.exceptions.BusinessException;
import com.xdp.lib.service.BaseService;
import com.xdp.lib.utils.Constants;
import com.xdp.lib.utils.MapperUtils;
import com.xdp.lib.utils.StaticContextAccessor;
import com.xdp.model.*;
import com.xdp.repository.BiddingPackageRepository;
import com.xdp.repository.BiddingReportRepository;
import com.xdp.repository.DataProcessAutoCallRepo;
import com.xdp.utils.MapUtils;
import com.xdp.utils.constant.ValidationCode;
import com.xdp.utils.enums.*;
import com.xdp.workflow.sdk.service.WorkflowService;
import io.vertx.core.json.JsonObject;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.apache.commons.lang3.StringUtils;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.sql.Timestamp;
import java.text.ParseException;
import java.time.Instant;
import java.time.Year;
import java.util.*;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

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
                biddingType, contractType, null, 1, null, 1,
                perm.getFull(), perm.getAllowItems(), perm.getGroups(), perm.getFollow(), perm.getOrg(),
                perm.getBiddingPackages(),
                pageable);

        dto = MapperUtils.map(paged.getContent(), BiddingReportListDto.class);

        for (int i = 0; i < dto.size(); i++) {
            BiddingReport e = paged.getContent().get(i);
            BiddingReportListDto d = dto.get(i);

            d.setCreatedDate(e.getCreateDate());
            d.setCreatedBy(e.getCreateBy());
        }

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

    public String genCode() {
        Year year = Year.now(); // Lấy năm hiện tại (VD: 2025)
        long count = repository.count() + 1; // Đếm số đơn đã có, +1 cho đơn sắp tạo

        String newCode;
        boolean codeExists;
        do {
            String formattedNumber = String.format("%04d", count); // Format về 4 chữ số, VD: 1 -> 0001
            newCode = "BCKQ-" + year + "-" + formattedNumber;
            // Kiểm tra xem code này đã tồn tại chưa
            codeExists = repository.existsByCode(newCode);

            if (codeExists) {
                count++; // Tăng count để tạo code mới
            }

        } while (codeExists); // Lặp lại cho đến khi tìm được code chưa tồn tại

        return newCode;
    }

    @Transactional
    public BiddingReportDto create(Long companyId, String actorId, BiddingReportCommand command) throws Exception {
        BiddingReport biddingReport = MapperUtils.map(command, BiddingReport.class);
        if(command.getDecisions() != null){
            biddingReport.setDecisions(new Gson().toJson(command.getDecisions()));
        }
        if(command.getNegotiateContracts() != null){
            biddingReport.setNegotiateContracts(new Gson().toJson(command.getNegotiateContracts()));
        }
        biddingReport.setCompanyId(companyId);
        biddingReport.setCreateBy(actorId);
        biddingReport.setUpdateBy(actorId);
        biddingReport.setCode(genCode());
        biddingReport.setState(BiddingReportStateEnum.NEW.getValue());
        biddingReport = repository.save(biddingReport);

        String entityName = Pattern.compile("(?=\\p{Upper})").splitAsStream(
                BiddingReport.class.getSimpleName()).map(String::toLowerCase).collect(Collectors.joining("_"));
        Map<String, Object> variables = MapUtils.processMapperData(JsonObject.mapFrom(biddingReport).getMap());
        workflowService.startRequest(RequestContext.of(companyId, actorId), biddingReport.getId(), entityName, entityName, biddingReport.getCode(), variables);
        return MapperUtils.map(biddingReport, BiddingReportDto.class);
    }

    @Transactional
    public BiddingReportDto update(Long companyId, String actorId, Long id, BiddingReportCommand command) {
        BiddingReport biddingReport = repository.findById(id)
                .orElseThrow(() -> new BusinessException(ValidationCode.not_found));

        // Chỉ update các field cần thiết, không dùng MapperUtils.map để tránh ghi đè
        if (command.getBiddingPackageId() != null) {
            biddingReport.setBiddingPackageId(command.getBiddingPackageId());
        }
        if (command.getBiddingPackageCode() != null) {
            biddingReport.setBiddingPackageCode(command.getBiddingPackageCode());
        }
        if (command.getBiddingPackageName() != null) {
            biddingReport.setBiddingPackageName(command.getBiddingPackageName());
        }
        if (command.getReportNumber() != null) {
            biddingReport.setReportNumber(command.getReportNumber());
        }
        if (command.getEvaluationMethods() != null) {
            biddingReport.setEvaluationMethods(command.getEvaluationMethods());
        }
        if (command.getSupplement() != null) {
            biddingReport.setSupplement(command.getSupplement());
        }

        // Xử lý decisions - chỉ update khi có dữ liệu mới
        if (command.getDecisions() != null) {
            biddingReport.setDecisions(new Gson().toJson(command.getDecisions()));
        }

        // Xử lý negotiateContracts - chỉ update khi có dữ liệu mới
        if (command.getNegotiateContracts() != null) {
            biddingReport.setNegotiateContracts(new Gson().toJson(command.getNegotiateContracts()));
        }

        // Update metadata
        biddingReport.setUpdateBy(actorId);
        biddingReport.setModifiedDate(Instant.now());

        repository.save(biddingReport);
        return MapperUtils.map(biddingReport, BiddingReportDto.class);
    }

    @Transactional
    public BiddingReportDto detail(Long companyId, String actorId, Long id) {
        BiddingReport biddingReport = repository.findById(id).orElseThrow(() -> new BusinessException(ValidationCode.not_found));
//        if(biddingReport.getDecisions() != null){
//            biddingReport.setDecisions(new Gson().toJson(biddingReport.getDecisions()));
//        }
//        if(biddingReport.getNegotiateContracts() != null){
//            biddingReport.setNegotiateContracts(new Gson().toJson(biddingReport.getNegotiateContracts()));
//        }
        BiddingReportDto biddingReportDto = MapperUtils.map(biddingReport, BiddingReportDto.class);
        biddingReportDto.buildConfigWorkflow();
        return biddingReportDto;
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
            put("executedAt", Instant.now());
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
        Instant now = Instant.now();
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
        var pr = repository.findByCompanyIdAndStatusAndId(cid, Constants.ENTITY_ACTIVE, Long.parseLong(req.get("processInstanceId").toString())).orElse(new BiddingReport());
        if (pr.isNew()) {
            throw new BusinessException("Không tìm thấy yêu cầu");
        }

        pr.setState(stage);
        repository.save(pr);

        //thay đổi trạng thái gói thầu sau khi phê duyệt dựa theo type bidding_report
        if (com.xdp.utils.constant.Constants.APPROVED.equalsIgnoreCase(stage)) {
            BiddingPackage biddingPackage = biddingPackageRepository.findByCode(pr.getBiddingPackageCode()).orElseThrow(
                    () -> new RuntimeException("Bidding Package not found with code: " + pr.getBiddingPackageCode())
            );
            if (VendorSelectionMethodEnum.VSM_ONE_PHASE_TWO_BRIEFCASE.getValue().equalsIgnoreCase(pr.getVendorSelectionMethod())) {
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
