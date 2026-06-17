package com.xdp.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.xdp.command.*;
import com.xdp.dto.BiddingPackageDto;
import com.xdp.dto.BpApprovalDto;
import com.xdp.dto.BpApprovalVendorReportDto;
import com.xdp.dto.CheckListPayloadDto;
import com.xdp.ebiddinglib.utils.enums.VendorSelectionMethodEnum;
import com.xdp.event.AsyncChangeStateEvent;
import com.xdp.event.AsyncCompleteAndCreateCheckListEvent;
import com.xdp.event.AsyncUpdateCheckListEvent;
import com.xdp.lib.dto.RequestContext;
import com.xdp.lib.exceptions.BusinessException;
import com.xdp.lib.utils.MapperUtils;
import com.xdp.lib.utils.StaticContextAccessor;
import com.xdp.model.*;
import com.xdp.repository.BiddingPackageApprovalItemRepo;
import com.xdp.repository.BiddingPackageApprovalRepository;
import com.xdp.repository.BiddingPackageRepository;
import com.xdp.repository.DataProcessAutoCallRepo;
import com.xdp.utils.MapUtils;
import com.xdp.utils.constant.Constants;
import com.xdp.utils.constant.ValidationCode;
import com.xdp.utils.enums.*;
import com.xdp.workflow.sdk.service.WorkflowService;
import io.vertx.core.json.JsonObject;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.sql.Timestamp;
import java.time.Instant;
import java.util.*;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class BiddingPackageApprovalService {
    private final BiddingPackageApprovalRepository approvalRepository;
    private final BiddingPackageApprovalItemRepo approvalItemRepo;
    private final BpApprovalProposeService bpApprovalProposeService;
    private final ObjectMapper objectMapper;
    private final BpApprovalVendorReportService bpApprovalVendorReportService;
    private final BiddingPackageService biddingPackageService;
    private final BiddingPackageRepository biddingPackageRepository;
    private final ApplicationEventPublisher applicationEventPublisher;
    private final WorkflowService workflowService;
    private final DataProcessAutoCallRepo dataProcessAutoCallRepo;

    @Transactional
    public BiddingPackageApproval create(Long companyId, String actorId, BpApprovalCreateUpdateCommand command)
            throws JsonProcessingException {
        Optional<BiddingPackageApproval> biddingPackageApprovalOptional = approvalRepository.findByCompanyIdAndBiddingPackageCodeAndVendorId(companyId, command.getBiddingPackageCode(), command.getVendorId());
        if (biddingPackageApprovalOptional.isPresent()) {
            throw new BusinessException("bidding_package_approval_exists");
        }
        String legalBase = null;
        String partialEstimateAmount = null;
        if (command.getLegalBase() != null && command.getLegalBase().size() > 0) {
            legalBase = objectMapper.writeValueAsString(command.getLegalBase());
        }
        if (command.getPartialEstimateAmount() != null && command.getPartialEstimateAmount().size() > 0) {
            partialEstimateAmount = StringUtils.join(command.getPartialEstimateAmount(), ";");
        }

        BiddingPackageApproval biddingPackageApproval = BiddingPackageApproval
                .builder()
                .companyId(companyId)
                .biddingPackageCode(command.getBiddingPackageCode())
                .biddingPackageName(command.getBiddingPackageName())
                .totalAmount(command.getTotalAmount())
                .vendorSelectionMethod(command.getVendorSelectionMethod())
                .biddingType(command.getBiddingType())
                .fundResource(command.getFundResource())
                .partialEstimateAmount(partialEstimateAmount)
                .title(command.getTitle())
                .legalBase(legalBase)
                .prCode(command.getPrCode())
                .contractCode(command.getContractCode())
                .itemHHDV(command.getItemHHDV())
                .itemExplanation(command.getItemExplanation())
                .itemHdType(command.getItemHdType())
                .contractNumber(command.getContractNumber())
                .executionTime(command.getExecutionTime())
                .reason(command.getReason())
                .vendorId(command.getVendorId())
                .startDate(command.getStartDate())
                .endDate(command.getEndDate())
                .currencyId(command.getCurrencyId())
                .totalValueAfterTax(command.getTotalValueAfterTax())
                .totalValueBeforeTax(command.getTotalValueBeforeTax())
                .taxAmount(command.getTaxAmount())
                .paymentTerms(command.getPaymentTerms())
                .additionalGrounds(command.getAdditionalGrounds())
                .state(BpApprovalStateEnum.NEW.getValue())
                .bpaState(BpApprovalStateEnum.NEW.getValue())
                .evaluationTime(command.getEvaluationTime())
                .partNumber(command.getPartNumber())
                .type(command.getType())
                .authorLevel(command.getAuthorLevel())
                .createBy(actorId)
                .build();

        BiddingPackageApproval savedApproval = approvalRepository.save(biddingPackageApproval);

        String entityName = Pattern.compile("(?=\\p{Upper})").splitAsStream(
                BiddingPackageApproval.class.getSimpleName()).map(String::toLowerCase).collect(Collectors.joining("_"));
        Map<String, Object> variables = MapUtils.processMapperData(JsonObject.mapFrom(savedApproval).getMap());
        workflowService.startRequest(RequestContext.of(companyId, actorId), savedApproval.getId() , entityName, entityName, biddingPackageApproval.getBiddingPackageName(), variables);

        if (command.getItems() != null) {
            List<BiddingPackageApprovalItem> existingItems = approvalItemRepo.findByBiddingPackageApprovalId(savedApproval.getId());

            // Map theo ID và theo cặp (biddingPackageApprovalId, itemId)
            Map<Long, BiddingPackageApprovalItem> existingById = existingItems.stream()
                    .filter(item -> item.getId() != null)
                    .collect(Collectors.toMap(BiddingPackageApprovalItem::getId, item -> item));

            Map<String, BiddingPackageApprovalItem> existingByCompositeKey = existingItems.stream()
                    .collect(Collectors.toMap(
                            item -> item.getBiddingPackageApprovalId() + "_" + item.getItemId(),
                            item -> item
                    ));

            Set<Long> incomingIds = new HashSet<>();
            List<BiddingPackageApprovalItem> itemsToSave = new ArrayList<>();

            for (BiddingPackageApprovalItem itemCmd : command.getItems()) {
                String compositeKey = savedApproval.getId() + "_" + itemCmd.getItemId();

                if (itemCmd.getId() == null) {
                    // Trường hợp có thể là khôi phục từ soft-delete hoặc là thêm mới hoàn toàn
                    BiddingPackageApprovalItem existItem = existingByCompositeKey.get(compositeKey);
                    if (existItem != null) {
                        // Khôi phục nếu từng tồn tại
                        existItem.setStatus(1);
                        existItem.setQuantity(itemCmd.getQuantity());
                        itemsToSave.add(existItem);
                        incomingIds.add(existItem.getId());
                    } else {
                        // Thêm mới
                        BiddingPackageApprovalItem newItem = new BiddingPackageApprovalItem();
                        newItem.setCompanyId(companyId);
                        newItem.setBiddingPackageApprovalId(savedApproval.getId());
                        newItem.setItemId(itemCmd.getItemId());
                        newItem.setQuantity(itemCmd.getQuantity());
                        newItem.setStatus(1);
                        itemsToSave.add(newItem);
                    }
                } else {
                    // Cập nhật thông tin
                    incomingIds.add(itemCmd.getId());
                    BiddingPackageApprovalItem existItem = existingById.get(itemCmd.getId());
                    if (existItem != null) {
                        existItem.setItemId(itemCmd.getItemId());
                        existItem.setQuantity(itemCmd.getQuantity());
                        existItem.setStatus(1);
                        itemsToSave.add(existItem);
                    }
                }
            }

            // Soft-delete những bản ghi không nằm trong danh sách gửi lên
            List<BiddingPackageApprovalItem> softDeleteItems = existingItems.stream()
                    .filter(item -> !incomingIds.contains(item.getId()))
                    .peek(item -> item.setStatus(0))
                    .collect(Collectors.toList());

            itemsToSave.addAll(softDeleteItems);
            approvalItemRepo.saveAll(itemsToSave);
        }

        Long id = savedApproval.getId();
        if (BpApprovalTypeEnum.VENDOR_SELECTION_PLAN_APPROVAL.getValue().equalsIgnoreCase(command.getType())) {
            bpApprovalProposeService.createOrUpdate(companyId, actorId, id, command.getProposes(), Constants.CMD_CREATE);
        }
        bpApprovalVendorReportService.createOrUpdate(companyId, actorId, id, command.getVendorReports(), Constants.CMD_CREATE);

        // Check list
        CheckListCompleteCommand completeCheckListDto = CheckListCompleteCommand.builder()
                .type(CheckListTypeEnum.CHECK_LIST_TYPE_290.getValue())
                .refType(DocumentAppraisalReport.class.getSimpleName())
                .refId(savedApproval.getBiddingPackageCode())
                .state(ObjectAssignStateEnum.COMPLETED.getValue())
                .userId(savedApproval.getCreateBy())
                .hardComplete(com.xdp.utils.constant.Constants.FORCE_UPDATE)
                .build();
        CheckListCreateCommand createCheckListDto = new CheckListCreateCommand();

        createCheckListDto = CheckListCreateCommand.builder()
                .biddingPackageCode(savedApproval.getBiddingPackageCode())
                .type(CheckListTypeEnum.CHECK_LIST_TYPE_300.getValue())
                .refType(DocumentAppraisalReport.class.getSimpleName())
                .refId(savedApproval.getBiddingPackageCode())
                .payload(CheckListPayloadDto.builder()
                        .type(BiddingPackage.class.getSimpleName())
                        .code(savedApproval.getBiddingPackageCode())
                        .name(StaticContextAccessor.getBean(BiddingPackageService.class).getBiddingPackageNameByCode(companyId, savedApproval.getBiddingPackageCode()))
                        .build()
                )
                .requireDone(com.xdp.utils.constant.Constants.REQUIRE_ALL)
                .masterUid(savedApproval.getCreateBy())
                .title("Trình ký TT/QĐ KQ Đánh giá kỹ thuật")
                .involve(List.of(savedApproval.getCreateBy()))
                .build();


        CheckListCompleteAndCreateCommand checkListCompleteAndCreateCommand = CheckListCompleteAndCreateCommand.builder()
                .completeCommand(completeCheckListDto)
                .createCommand(createCheckListDto)
                .build();

        applicationEventPublisher.publishEvent(new AsyncCompleteAndCreateCheckListEvent(this, companyId, 0, null, checkListCompleteAndCreateCommand));
        return savedApproval;
    }

    //@Transactional(readOnly = true)
    public BpApprovalDto findOne(Long companyId, String actorId, Long id) {
        Optional<BiddingPackageApproval> biddingPackageApproval = approvalRepository.findByCompanyIdAndIdAndStatus
                (companyId, id, Constants.ENTITY_ACTIVE);
        if (biddingPackageApproval.isEmpty()) {
            throw new BusinessException("bidding_package_approval_not_found");
        }
        BpApprovalDto dto = MapperUtils.map(biddingPackageApproval.get(), BpApprovalDto.class);
        List<BpApprovalPropose> proposes = bpApprovalProposeService.findByBpApproval(companyId, id);
        if (proposes != null && proposes.size() > 0) {
            dto.setProposes(proposes);
        }
        List<BpApprovalVendorReportDto> vendorReportDtos = bpApprovalVendorReportService.filterByBpApproval(companyId, id);
        dto.setVendorReports(vendorReportDtos);
        List<BiddingPackageApprovalItem> items = approvalItemRepo.findByBiddingPackageApprovalId(id);
        dto.setItems(items);
        dto.buildConfigWorkflow();
        return dto;
    }

    @Transactional(readOnly = true)
    public List<BpApprovalDto> findByBiddingPackage(Long companyId, String actorId, String biddingPackageCode, String type) {
        if (StringUtils.isEmpty(type)) {
            type = null;
        }
        List<BiddingPackageApproval> biddingPackageApprovals = approvalRepository.filter
                (companyId, biddingPackageCode, Constants.ENTITY_ACTIVE, null, type);
        if (biddingPackageApprovals.isEmpty()) {
            return new ArrayList<>();
        }
        List<BpApprovalDto> dto = MapperUtils.map(biddingPackageApprovals, BpApprovalDto.class);
        dto.forEach(bpApprovalDto -> {
            List<BiddingPackageApprovalItem> items = approvalItemRepo.findByBiddingPackageApprovalId(bpApprovalDto.getId());
            bpApprovalDto.setItems(items);
        });
        return dto;
    }

    @Transactional
    public BiddingPackageApproval update(Long companyId, String actorId, Long id, BpApprovalCreateUpdateCommand command) throws JsonProcessingException {
        Optional<BiddingPackageApproval> biddingPackageApprovalOptional = approvalRepository.findByCompanyIdAndIdAndStatus
                (companyId, id, Constants.ENTITY_ACTIVE);
        if (biddingPackageApprovalOptional.isEmpty()) {
            throw new BusinessException("bidding_package_approval_not_found");
        }
        String legalBase = null;
        if (command.getLegalBase() != null && command.getLegalBase().size() > 0) {
            legalBase = objectMapper.writeValueAsString(command.getLegalBase());
        }
        BiddingPackageApproval biddingPackageApproval = biddingPackageApprovalOptional.get();
//        set value of field by type
        biddingPackageApproval.setTitle(command.getTitle());
        biddingPackageApproval.setEvaluationTime(command.getEvaluationTime());
        biddingPackageApproval.setLegalBase(legalBase);
        biddingPackageApproval.setAdditionalGrounds(command.getAdditionalGrounds());
        biddingPackageApproval.setUpdateBy(actorId);
        biddingPackageApproval.setModifiedDate(Instant.now());
        biddingPackageApproval.setAuthorLevel(command.getAuthorLevel());

        biddingPackageApproval.setPrCode(command.getPrCode());
        biddingPackageApproval.setContractCode(command.getContractCode());
        biddingPackageApproval.setItemHHDV(command.getItemHHDV());
        biddingPackageApproval.setItemExplanation(command.getItemExplanation());
        biddingPackageApproval.setItemHdType(command.getItemHdType());
        biddingPackageApproval.setContractNumber(command.getContractNumber());
        biddingPackageApproval.setExecutionTime(command.getExecutionTime());
        biddingPackageApproval.setReason(command.getReason());
        biddingPackageApproval.setVendorId(command.getVendorId());
        biddingPackageApproval.setStartDate(command.getStartDate());
        biddingPackageApproval.setEndDate(command.getEndDate());
        biddingPackageApproval.setCurrencyId(command.getCurrencyId());
        biddingPackageApproval.setTaxAmount(command.getTaxAmount());
        biddingPackageApproval.setTotalValueAfterTax(command.getTotalValueAfterTax());
        biddingPackageApproval.setTotalValueBeforeTax(command.getTotalValueBeforeTax());
        biddingPackageApproval.setPaymentTerms(command.getPaymentTerms());
        approvalRepository.save(biddingPackageApproval);

        if (command.getItems() != null) {
            List<BiddingPackageApprovalItem> existingItems = approvalItemRepo.findByBiddingPackageApprovalId(biddingPackageApproval.getId());

            // Map theo ID và theo cặp (biddingPackageApprovalId, itemId)
            Map<Long, BiddingPackageApprovalItem> existingById = existingItems.stream()
                    .filter(item -> item.getId() != null)
                    .collect(Collectors.toMap(BiddingPackageApprovalItem::getId, item -> item));

            Map<String, BiddingPackageApprovalItem> existingByCompositeKey = existingItems.stream()
                    .collect(Collectors.toMap(
                            item -> item.getBiddingPackageApprovalId() + "_" + item.getItemId(),
                            item -> item
                    ));

            Set<Long> incomingIds = new HashSet<>();
            List<BiddingPackageApprovalItem> itemsToSave = new ArrayList<>();

            for (BiddingPackageApprovalItem itemCmd : command.getItems()) {
                String compositeKey = biddingPackageApproval.getId() + "_" + itemCmd.getItemId();

                if (itemCmd.getId() == null) {
                    // Trường hợp có thể là khôi phục từ soft-delete hoặc là thêm mới hoàn toàn
                    BiddingPackageApprovalItem existItem = existingByCompositeKey.get(compositeKey);
                    if (existItem != null) {
                        // Khôi phục nếu từng tồn tại
                        existItem.setStatus(1);
                        existItem.setQuantity(itemCmd.getQuantity());
                        itemsToSave.add(existItem);
                        incomingIds.add(existItem.getId());
                    } else {
                        // Thêm mới
                        BiddingPackageApprovalItem newItem = new BiddingPackageApprovalItem();
                        newItem.setBiddingPackageApprovalId(biddingPackageApproval.getId());
                        newItem.setItemId(itemCmd.getItemId());
                        newItem.setQuantity(itemCmd.getQuantity());
                        newItem.setStatus(1);
                        itemsToSave.add(newItem);
                    }
                } else {
                    // Cập nhật thông tin
                    incomingIds.add(itemCmd.getId());
                    BiddingPackageApprovalItem existItem = existingById.get(itemCmd.getId());
                    if (existItem != null) {
                        existItem.setItemId(itemCmd.getItemId());
                        existItem.setQuantity(itemCmd.getQuantity());
                        existItem.setStatus(1);
                        itemsToSave.add(existItem);
                    }
                }
            }

            // Soft-delete những bản ghi không nằm trong danh sách gửi lên
            List<BiddingPackageApprovalItem> softDeleteItems = existingItems.stream()
                    .filter(item -> !incomingIds.contains(item.getId()))
                    .peek(item -> item.setStatus(0))
                    .collect(Collectors.toList());

            itemsToSave.addAll(softDeleteItems);
            approvalItemRepo.saveAll(itemsToSave);
        }

        if (BpApprovalTypeEnum.VENDOR_SELECTION_PLAN_APPROVAL.getValue().equalsIgnoreCase(biddingPackageApproval.getType())) {
            bpApprovalProposeService.createOrUpdate(companyId, actorId, id, command.getProposes(), Constants.CMD_UPDATE);
        }
        bpApprovalVendorReportService.createOrUpdate(companyId, actorId, id, command.getVendorReports(), Constants.CMD_UPDATE);
        return biddingPackageApproval;
    }

    @Transactional
    public BiddingPackageApproval changeState(Long companyId, String actorId, Long id, HsStateCommand stateCommand) {
        Optional<BiddingPackageApproval> biddingPackageApprovalOptional = approvalRepository.findByCompanyIdAndIdAndStatus
                (companyId, id, Constants.ENTITY_ACTIVE);
        if (biddingPackageApprovalOptional.isEmpty()) {
            throw new BusinessException("bidding_package_approval_not_found");
        }
        BiddingPackageApproval biddingPackageApproval = biddingPackageApprovalOptional.get();
        biddingPackageApproval.setBpaState(stateCommand.getNextState());
        biddingPackageApproval.setModifiedDate(Instant.now());

        if (BpApprovalStateEnum.PENDING.getValue().equals(stateCommand.getNextState())) {
            String state = "PENDING_RESULT_TECH";
            BiddingPackageDto biddingPackageDto = biddingPackageService.findOne(companyId, biddingPackageApproval.getBiddingPackageCode());
            if (biddingPackageDto.getBpaState().equals(BiddingPackageEnum.REVIEW_TECHNICAL_PROPOSAL.getValue()) ||
                    biddingPackageDto.getBpaState().equals(BiddingPackageEnum.APPRAISAL_TECHNICAL.getValue())) {
                biddingPackageService.changeState(companyId, actorId, biddingPackageApproval.getBiddingPackageCode(), state, null);
            }

            CheckListCompleteCommand completeCheckListDto = CheckListCompleteCommand.builder()
                    .type(CheckListTypeEnum.CHECK_LIST_TYPE_300.getValue())
                    .refType(DocumentAppraisalReport.class.getSimpleName())
                    .refId(biddingPackageApproval.getBiddingPackageCode())
                    .state(ObjectAssignStateEnum.IN_PROGRESS.getValue())
                    .bpaState(ObjectAssignStateEnum.IN_PROGRESS.getValue())
                    .userId(biddingPackageApproval.getCreateBy())
                    .hardComplete(com.xdp.utils.constant.Constants.FORCE_UPDATE)
                    .build();
            applicationEventPublisher.publishEvent(new AsyncUpdateCheckListEvent(this, companyId, 0, null, completeCheckListDto));
        }

        if (BpApprovalStateEnum.APPROVED.getValue().equals(stateCommand.getNextState())) {
            String state = null;
            if (BpApprovalTypeEnum.VENDOR_SELECTION_PLAN_APPROVAL.getValue().equals(biddingPackageApproval.getType())) {
                state = BiddingPackageEnum.VENDOR_SELECTION_COMPLETE.getValue();
            } else if (BpApprovalTypeEnum.TECHNICAL_APPROVAL.getValue().equals(biddingPackageApproval.getType())) {
//                state = BiddingPackageEnum.COMPLETE_TECHNICAL_PROPOSAL.getValue();
                state = "APPROVED_RESULT_TECH";
            }
            biddingPackageService.changeState(companyId, actorId, biddingPackageApproval.getBiddingPackageCode(), state, null);

            Optional<BiddingPackage> biddingPackageOptional = biddingPackageRepository.findByCodeAndStatus(biddingPackageApproval.getBiddingPackageCode(), Constants.ENTITY_ACTIVE);
            if (biddingPackageOptional.isPresent()) {
                // Check list
                CheckListCompleteCommand completeCheckListDto = CheckListCompleteCommand.builder()
                        .type(Objects.equals(biddingPackageOptional.get().getOverCostEstimate(), "UNDER_ESTIMATE_COST")
                                ? CheckListTypeEnum.CHECK_LIST_TYPE_300.getValue() : CheckListTypeEnum.CHECK_LIST_TYPE_540.getValue())
                        .refType(DocumentAppraisalReport.class.getSimpleName())
                        .refId(biddingPackageApproval.getBiddingPackageCode())
                        .state(ObjectAssignStateEnum.COMPLETED.getValue())
                        .bpaState(ObjectAssignStateEnum.COMPLETED.getValue())
                        .userId(biddingPackageApproval.getCreateBy())
                        .hardComplete(com.xdp.utils.constant.Constants.FORCE_UPDATE)
                        .build();
                CheckListCreateCommand createCheckListDto = new CheckListCreateCommand();

                createCheckListDto = CheckListCreateCommand.builder()
                        .biddingPackageCode(biddingPackageApproval.getBiddingPackageCode())
                        .type(Objects.equals(biddingPackageOptional.get().getOverCostEstimate(), "UNDER_ESTIMATE_COST")
                                ? CheckListTypeEnum.CHECK_LIST_TYPE_310.getValue() : CheckListTypeEnum.CHECK_LIST_TYPE_550.getValue())
                        .refType(BidsOpenReport.class.getSimpleName())
                        .refId(biddingPackageApproval.getBiddingPackageCode())
                        .payload(CheckListPayloadDto.builder()
                                .type(BiddingPackage.class.getSimpleName())
                                .code(biddingPackageApproval.getBiddingPackageCode())
                                .name(StaticContextAccessor.getBean(BiddingPackageService.class).getBiddingPackageNameByCode(companyId, biddingPackageApproval.getBiddingPackageCode()))
                                .build()
                        )
                        .requireDone(com.xdp.utils.constant.Constants.REQUIRE_ALL)
                        .masterUid(biddingPackageApproval.getCreateBy())
                        .title("Trình ký TT/QĐ KQ Đánh giá kỹ thuật")
                        .involve(List.of(biddingPackageApproval.getCreateBy()))
                        .build();


                CheckListCompleteAndCreateCommand checkListCompleteAndCreateCommand = CheckListCompleteAndCreateCommand.builder()
                        .completeCommand(completeCheckListDto)
                        .createCommand(createCheckListDto)
                        .build();

                applicationEventPublisher.publishEvent(new AsyncCompleteAndCreateCheckListEvent(this, companyId, 0, null, checkListCompleteAndCreateCommand));
            }
        }
        if (BpApprovalStateEnum.CANCELED.getValue().equals(stateCommand.getNextState())
                && BpApprovalTypeEnum.VENDOR_SELECTION_PLAN_APPROVAL.getValue().equals(biddingPackageApproval.getType())) {
            BiddingPackageCancelCommand command = BiddingPackageCancelCommand.builder()
                    .content("huy o to trinh, quyet dinh phe duyet ket qua lua chon nha thau")
                    .build();
            biddingPackageService.cancelEvaluationInBiddingPackage(companyId, actorId,
                    biddingPackageApproval.getBiddingPackageCode(), command, Constants.INDIRECT_ACTION);
        }

        HashMap<String, Object> changeCmd = new HashMap<>() {{
            put("refType", BiddingPackageApproval.class.getSimpleName());
            put("refId", id);
            put("state", biddingPackageApproval.getBpaState());
            put("executedPerson", biddingPackageApproval.getCreateBy());
            put("executedAt", Instant.now());
        }};
        applicationEventPublisher.publishEvent(new AsyncChangeStateEvent(this, companyId, 0, "AsyncChangeStateEvent", changeCmd));

        return approvalRepository.save(biddingPackageApproval);
    }

    @Transactional
    public void cancelByBiddingPackage(Long companyId, String actorId, String biddingPackageCode, HsStateCommand stateCommand, String task) {
        List<BiddingPackageApproval> biddingPackageApprovals = approvalRepository.filterForCancelEvaluation
                (companyId, biddingPackageCode, Constants.ENTITY_ACTIVE, BpApprovalStateEnum.CANCELED.getValue());
        Instant now = Instant.now();
        for (BiddingPackageApproval item : biddingPackageApprovals) {
            item.setBpaState(stateCommand.getNextState());
            item.setModifiedDate(now);
            item.setTask(task);
            item.setUpdateBy(actorId);
        }
        approvalRepository.saveAll(biddingPackageApprovals);
    }

    /**
     * handle result from eoffice after sign off
     *
     * @param companyId
     * @param id
     * @param state
     * @param reason
     */
    public void handleEOffice(Long companyId, Long id, EOStateEnum state, String reason) {
        BiddingPackageApproval biddingPackageApproval = approvalRepository.findById(id).orElseThrow(() -> new BusinessException(ValidationCode.not_found));

        String nexState = null;
        if (state == EOStateEnum.APPROVED) {
            nexState = HsStateEnum.APPROVED.getValue();

        } else if (state == EOStateEnum.REJECTED) {
            nexState = HsStateEnum.CANCELED.getValue();

        } else if (state == EOStateEnum.CANCELED) {
            nexState = HsStateEnum.CANCELED.getValue();

        } else if (state == EOStateEnum.SIGNING) {
            nexState = HsStateEnum.PENDING.getValue();

        } else if (state == EOStateEnum.RETURNED) {
            nexState = HsStateEnum.REJECTED.getValue();

        } else if (state == EOStateEnum.DRAFT) {
            nexState = HsStateEnum.RECALL.getValue();

        } else {
            // nexState = null;
        }
        if (nexState != null) {
            HsStateCommand nextState = HsStateCommand.builder().nextState(nexState).build();
            changeState(companyId, null, id, nextState);
        }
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
        var pr = approvalRepository.findByCompanyIdAndStatusAndId(cid, Constants.ENTITY_ACTIVE, Long.parseLong(req.get("processInstanceId").toString())).orElse(new BiddingPackageApproval());
        if (pr.isNew()) {
            throw new BusinessException("Không tìm thấy yêu cầu");
        }
        if (Constants.APPROVED.equalsIgnoreCase(stage)) {
            BiddingPackage biddingPackage = biddingPackageRepository.findByCode(pr.getBiddingPackageCode())
                    .orElseThrow(() -> new BusinessException("Bidding Package not found with code: " + pr.getBiddingPackageCode()));
            if (VendorSelectionMethodEnum.VSM_ONE_PHASE_TWO_BRIEFCASE.getValue()
                    .equalsIgnoreCase(biddingPackage.getVendorSelectionMethod())) {
                if (BpApprovalTypeEnum.TECHNICAL_APPROVAL.getValue().equalsIgnoreCase(pr.getType())) {
                    biddingPackage.setState(BiddingPackageEnum.APPROVED_RESULT_TECH.getValue());
                } else if (BpApprovalTypeEnum.VENDOR_SELECTION_PLAN_APPROVAL.getValue().equalsIgnoreCase(pr.getType())) {
                    biddingPackage.setState(BiddingPackageEnum.VENDOR_SELECTION_COMPLETE.getValue());
                }
            } else if (VendorSelectionMethodEnum.VSM_ONE_PHASE_ONE_BRIEFCASE.getValue()
                    .equalsIgnoreCase(biddingPackage.getVendorSelectionMethod())) {
                biddingPackage.setState(BiddingPackageEnum.VENDOR_SELECTION_COMPLETE.getValue());
            } else if (Constants.PURCHASE_REGULAR.equalsIgnoreCase(biddingPackage.getType())) {
                biddingPackage.setState(BiddingPackageEnum.VENDOR_SELECTION_COMPLETE.getValue());
            }
            biddingPackageRepository.save(biddingPackage);
        }
        pr.setBpaState(stage);
        approvalRepository.save(pr);
    }

    public void syncCancel(Long cid, String uid, Map<String, Object> req) {
        syncStage(cid, uid, Constants.CANCELED, req); // 3 phê duyệt
    }

    public void checkLogError(String data, String error) {
        var dataProcess = new DataProcessAutoCall();
        dataProcess.setData(data);
        dataProcess.setError(error);
        dataProcessAutoCallRepo.save(dataProcess);
    }
}
