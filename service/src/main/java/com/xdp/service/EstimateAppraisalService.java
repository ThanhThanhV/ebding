package com.xdp.service;

import com.xdp.command.CheckListCompleteCommand;
import com.xdp.command.CheckListCreateCommand;
import com.xdp.command.EaCreateUpdateCommand;
import com.xdp.command.EaStateCommand;
import com.xdp.dto.*;
import com.xdp.event.*;
import com.xdp.lib.exceptions.BusinessException;
import com.xdp.lib.utils.Loggable;
import com.xdp.lib.utils.MapperUtils;
import com.xdp.lib.utils.StaticContextAccessor;
import com.xdp.model.EstimateAppraisal;
import com.xdp.model.PurchaseRequisition;
import com.xdp.repository.EstimateAppraisalRepository;
import com.xdp.repository.PurchaseRequisitionRepository;
import com.xdp.utils.DateFormatter;
import com.xdp.utils.constant.Constants;
import com.xdp.utils.constant.ValidationCode;
import com.xdp.utils.enums.CheckListTypeEnum;
import com.xdp.utils.enums.EOStateEnum;
import com.xdp.utils.enums.EstimateAppraisalEnum;
import com.xdp.utils.enums.ObjectAssignStateEnum;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.sql.Timestamp;
import java.text.ParseException;
import java.time.Instant;
import java.util.*;

@Service
@RequiredArgsConstructor
public class EstimateAppraisalService implements Loggable {
    private final EstimateAppraisalRepository estimateAppraisalRepository;
    private final EstimateAppraisalDecisionService estimateAppraisalDecisionService;
    private final ApplicationEventPublisher applicationEventPublisher;

    private final PurchaseRequisitionRepository purchaseRequisitionRepository;

    //@Transactional(readOnly = true)
    public EstimateAppraisalDto findOne(Long companyId, String actorId, String id) {
        Optional<EstimateAppraisal> estimateAppraisalOptional = estimateAppraisalRepository.findByCompanyIdAndIdAndStatus
                (companyId, id, Constants.ENTITY_ACTIVE);
        if (estimateAppraisalOptional.isEmpty()) {
            throw new BusinessException("estimate_appraisal_not_found");
        }
        EstimateAppraisalDto dto = MapperUtils.map(estimateAppraisalOptional.get(), EstimateAppraisalDto.class);
        List<EaDecisionDto> decisionDtos = estimateAppraisalDecisionService.filterByEstimateAppraisal(companyId, dto.getId());
        dto.setDecisions(decisionDtos);
        return dto;
    }

    //@Transactional(readOnly = true)
    public List<EstimateAppraisalDto> findByPrNumber(Long companyId, String actorId, String prNumber) {
        List<EstimateAppraisal> estimateAppraisalOptional = estimateAppraisalRepository.findByCompanyIdAndPrNumberAndStatus
                (companyId, prNumber, Constants.ENTITY_ACTIVE);
        return MapperUtils.map(estimateAppraisalOptional, EstimateAppraisalDto.class);
    }

    //@Transactional(readOnly = true)
    public EstimateAppraisalDto findActiveEstimateAppraisal(Long companyId, String actorId, String prNumber) {
        Optional<EstimateAppraisal> estimateAppraisalOptional = estimateAppraisalRepository.findByCompanyIdAndPrNumberAndStatusAndStateNot
                (companyId, prNumber, Constants.ENTITY_ACTIVE, EstimateAppraisalEnum.CANCELED.getValue());
        if (estimateAppraisalOptional.isEmpty()) {
            return new EstimateAppraisalDto();
        }
        EstimateAppraisalDto dto = MapperUtils.map(estimateAppraisalOptional.get(), EstimateAppraisalDto.class);
        List<EaDecisionDto> decisionDtos = estimateAppraisalDecisionService.filterByEstimateAppraisal(companyId, dto.getId());
        dto.setDecisions(decisionDtos);
        return dto;
    }

    //@Transactional(readOnly = true)
    public Map<String, EstimateAppraisal> findActiveEstimateAppraisalV2(Long companyId, String actorId, List<String> prNumbers) {
        Map<String, EstimateAppraisal> map = new HashMap<>();
        List<EstimateAppraisal> estimateAppraisals = estimateAppraisalRepository.findAllByCompanyIdAndPrNumberInAndStatusAndStateNot
                (companyId, prNumbers, Constants.ENTITY_ACTIVE, EstimateAppraisalEnum.CANCELED.getValue());
        if (estimateAppraisals.isEmpty()) {
            return map;
        }
        for (EstimateAppraisal item : estimateAppraisals) {
            for (String prNumber : prNumbers) {
                if (item.getPrNumber().equals(prNumber)) {
                    map.put(item.getPrNumber(), item);
                }
            }
        }
        return map;
    }

    @Transactional
    public EstimateAppraisalDto changeState(Long companyId, String actorId, String id, EaStateCommand command) {
        Optional<EstimateAppraisal> estimateAppraisalOptional = estimateAppraisalRepository.findByCompanyIdAndIdAndStatus
                (companyId, id, Constants.ENTITY_ACTIVE);
        if (estimateAppraisalOptional.isEmpty()) {
            throw new BusinessException("estimate_appraisal_not_found");
        }
        EstimateAppraisal estimateAppraisal = estimateAppraisalOptional.get();
        estimateAppraisal.setState(command.getNextState());
        estimateAppraisal.setModifiedDate(Date.from(Instant.now()));
        estimateAppraisal.setUpdateBy(actorId);
        EstimateAppraisal savedEA = estimateAppraisalRepository.save(estimateAppraisal);

        HashMap<String, Object> changeCmd = new HashMap<>() {{
            put("refType", EstimateAppraisal.class.getSimpleName());
            put("refId", id);
            put("state", savedEA.getState());
            put("executedPerson", savedEA.getCreateBy());
            put("executedAt", new Timestamp((new Date()).getTime()));
        }};
        applicationEventPublisher.publishEvent(new AsyncChangeStateEvent(this, companyId, 0, "AsyncChangeStateEvent", changeCmd));

        Optional<PurchaseRequisition> newPurchaseRequisitionOp = purchaseRequisitionRepository.findByPrNumber(estimateAppraisal.getPrNumber());
        // create check list for buyer

        if (estimateAppraisal.getState().equals("NEW")) {
            CheckListCompleteCommand completeCheckListDto = CheckListCompleteCommand.builder()
                    .type(CheckListTypeEnum.CHECK_LIST_TYPE_30.getValue())
                    .refType(EstimateAppraisal.class.getSimpleName())
                    .refId(estimateAppraisal.getPrNumber())
                    .state(ObjectAssignStateEnum.IN_PROGRESS.getValue())
                    .userId(estimateAppraisal.getCreateBy())
                    .hardComplete(com.xdp.utils.constant.Constants.FORCE_UPDATE)
                    .build();
            applicationEventPublisher.publishEvent(new AsyncUpdateCheckListEvent(this, companyId, 0, null, completeCheckListDto));
        }
        if (command.getNextState().equals("APPROVED")) {
            if (newPurchaseRequisitionOp.isPresent()) {
                CheckListCompleteCommand completeCheckListDto = CheckListCompleteCommand.builder()
                        .type(CheckListTypeEnum.CHECK_LIST_TYPE_30.getValue())
                        .refType(EstimateAppraisal.class.getSimpleName())
                        .refId(estimateAppraisal.getPrNumber())
                        .state(ObjectAssignStateEnum.COMPLETED.getValue())
                        .userId(estimateAppraisal.getCreateBy())
                        .hardComplete(com.xdp.utils.constant.Constants.FORCE_UPDATE)
                        .build();
                applicationEventPublisher.publishEvent(new AsyncCompleteCheckListEvent(this, companyId, 0, null, completeCheckListDto));
            }
        }


        return MapperUtils.map(savedEA, EstimateAppraisalDto.class);
    }

    @Transactional
    public EstimateAppraisalDto createOrUpdate(Long companyId, String actorId, EaCreateUpdateCommand createUpdateCommand) {
        Optional<EstimateAppraisal> estimateAppraisalOptional = estimateAppraisalRepository.findByCompanyIdAndPrNumberAndStatusAndStateNot
                (companyId, createUpdateCommand.getPrNumber(), Constants.ENTITY_ACTIVE, EstimateAppraisalEnum.CANCELED.getValue());
        EstimateAppraisal estimateAppraisal;
        if (estimateAppraisalOptional.isEmpty()) {
            estimateAppraisal = create(companyId, actorId, createUpdateCommand);
        } else {
            estimateAppraisal = update(actorId, estimateAppraisalOptional.get(), createUpdateCommand);
        }

        EaCreateUpdateDto createUpdateDto = EaCreateUpdateDto.builder()
                .estimateAppraisalId(estimateAppraisal.getId())
                .actorId(actorId)
                .decisionCreateCommandList(createUpdateCommand.getDecisions())
                .build();
        applicationEventPublisher.publishEvent(new EaCreateUpdateEvent(companyId, createUpdateDto));

        return MapperUtils.map(estimateAppraisal, EstimateAppraisalDto.class);
    }

    private EstimateAppraisal create(Long companyId, String actorId, EaCreateUpdateCommand command) {

//        if(!(PurchaseRequisitionStateEnum.ESTIMATED.getValue().equals(command.getPrState())
//                && command.getTotalBaseAmount().compareTo(Constants.MIN_ESTIMATE_APPRAISAL_AMOUNT) > 0)){
//            throw new BusinessException("condition_create_estimate_appraisal_invalid");
//        }
        Date requestDate, approvedDate, validFrom;
        try {
            requestDate = DateFormatter.formatDate(command.getRequestDate());
            approvedDate = DateFormatter.formatDate(command.getApprovedDate());
            validFrom = DateFormatter.formatDate(command.getValidFrom());
        } catch (ParseException parseException) {
            throw new BusinessException("date_format_invalid");
        }

        EstimateAppraisal estimateAppraisal = EstimateAppraisal.builder()
                .companyId(companyId)
                .prNumber(command.getPrNumber())
                .divisionRefNo(command.getDivisionRefNo())
                .prName(command.getPrName())
                .requestDate(requestDate)
                .costEstimateRefNo(command.getCostEstimateRefNo())
                .approvedDate(approvedDate)
                .state(EstimateAppraisalEnum.NEW.getValue())
                .estimateReleaseUnit(command.getEstimateReleaseUnit())
                .budgetingAndAppraisalProcess(command.getBudgetingAndAppraisalProcess())
                .estimator(command.getEstimator())
                .validFrom(validFrom)
                .legalBasisAppreciate(command.getLegalBasisAppreciate())
                .comment(command.getComment())
                .estimateReleaseAppreciate(command.getEstimateReleaseAppreciate())
                .evaluationResult(command.getEvaluationResult())
                .inappropriateContent(command.getInappropriateContent())
                .estimateContentAppreciate(command.getEstimateContentAppreciate())
                .unresponsiveContent(command.getUnresponsiveContent())
                .estimateDeterminingMethod(command.getEstimateDeterminingMethod())
                .approvedCapitalValue(command.getApprovedCapitalValue())
                .estimatedValueAfterAppraisal(command.getEstimatedValueAfterAppraisal())
                .differentialFee(command.getDifferentialFee())
                .remark(command.getRemark())
                .decisionNo(command.getDecisionNo())
                .authorLevel(command.getAuthorLevel())
                .decisionPublishDate(command.getDecisionPublishDate())
                .reportNumber(command.getReportNumber())
                .createBy(actorId)
                .build();

//        publish event to update cost estimate process in pr
        EaCreateDto dto = EaCreateDto.builder()
                .currentState(EstimateAppraisalEnum.NEW.getValue())
                .prNumber(estimateAppraisal.getPrNumber())
                .build();
        applicationEventPublisher.publishEvent(new EaCreateEvent(companyId, dto));
        Optional<PurchaseRequisition> newPurchaseRequisitionOp = purchaseRequisitionRepository.findByPrNumber(estimateAppraisal.getPrNumber());
        // create check list for buyer
        if (newPurchaseRequisitionOp.isPresent()) {
            PurchaseRequisition newPurchaseRequisition = newPurchaseRequisitionOp.get();
            CheckListCreateCommand createCheckListDto = CheckListCreateCommand.builder()
                    .type(CheckListTypeEnum.CHECK_LIST_TYPE_30.getValue())
                    .refType(EstimateAppraisal.class.getSimpleName())
                    .refId(estimateAppraisal.getPrNumber())
                    .payload(CheckListPayloadDto.builder()
                            .type(EstimateAppraisal.class.getSimpleName())
                            .code(newPurchaseRequisition.getDivisionRefNo())
                            .number(estimateAppraisal.getPrNumber())
                            .name(estimateAppraisal.getPrName())
                            .build()
                    )
                    .requireDone(Constants.REQUIRE_ALL)
                    .masterUid(newPurchaseRequisition.getBuyerUid())
                    .title("Tạo thẩm định dự toán")
                    .involve(List.of(newPurchaseRequisition.getBuyerUid()))
                    .priority(newPurchaseRequisition.getPriority())
                    .build();
            applicationEventPublisher.publishEvent(new AsyncCreateCheckListEvent(this, companyId, 0, null, createCheckListDto));
        }
        return estimateAppraisalRepository.save(estimateAppraisal);
    }

    private EstimateAppraisal update(String actorId, EstimateAppraisal estimateAppraisal,
                                     EaCreateUpdateCommand command) {
        List<String> estimateAppraisalStates = List.of(
                EstimateAppraisalEnum.NEW.getValue(),
                EstimateAppraisalEnum.REJECTED.getValue(),
                EstimateAppraisalEnum.RECALL.getValue(),
                EstimateAppraisalEnum.REWORK.getValue()
        );
        if (!estimateAppraisalStates.contains(estimateAppraisal.getState())) {
            throw new BusinessException("estimate_appraisal_state_invalid");
        }
        Date validFrom;
        try {
            validFrom = DateFormatter.formatDate(command.getValidFrom());
        } catch (ParseException parseException) {
            throw new BusinessException("date_format_invalid");
        }
        estimateAppraisal.setBudgetingAndAppraisalProcess(command.getBudgetingAndAppraisalProcess());
        estimateAppraisal.setValidFrom(validFrom);
        estimateAppraisal.setLegalBasisAppreciate(command.getLegalBasisAppreciate());
        estimateAppraisal.setComment(command.getComment());
        estimateAppraisal.setLegalBasisAppreciate(command.getLegalBasisAppreciate());
        estimateAppraisal.setComment(command.getComment());
        estimateAppraisal.setEstimateReleaseAppreciate(command.getEstimateReleaseAppreciate());
        estimateAppraisal.setInappropriateContent(command.getInappropriateContent());
        estimateAppraisal.setEstimateContentAppreciate(command.getEstimateContentAppreciate());
        estimateAppraisal.setUnresponsiveContent(command.getUnresponsiveContent());
        estimateAppraisal.setEstimateDeterminingMethod(command.getEstimateDeterminingMethod());
        estimateAppraisal.setApprovedCapitalValue(command.getApprovedCapitalValue());
        estimateAppraisal.setEstimatedValueAfterAppraisal(command.getEstimatedValueAfterAppraisal());
        estimateAppraisal.setDifferentialFee(command.getDifferentialFee());
        estimateAppraisal.setRemark(command.getRemark());
        estimateAppraisal.setDecisionNo(command.getDecisionNo());
        estimateAppraisal.setAuthorLevel(command.getAuthorLevel());
        estimateAppraisal.setDecisionPublishDate(command.getDecisionPublishDate());
        estimateAppraisal.setUpdateBy(actorId);
        estimateAppraisal.setModifiedDate(Date.from(Instant.now()));
        estimateAppraisal.setEvaluationResult(command.getEvaluationResult());
        estimateAppraisal.setReportNumber(command.getReportNumber());
        return estimateAppraisalRepository.save(estimateAppraisal);
    }

    public void handleEOffice(Long companyId, String id, EOStateEnum state, String reason) {
        EstimateAppraisal estimateAppraisal = estimateAppraisalRepository.findById(id).orElseThrow(() -> new BusinessException(ValidationCode.not_found));

        String nexState = null;
        if (state == EOStateEnum.APPROVED) {
            if (Objects.equals(estimateAppraisal.getEvaluationResult(), "validEstimate")) {
                nexState = EstimateAppraisalEnum.APPROVED.getValue();
            } else {
                nexState = EstimateAppraisalEnum.REWORK.getValue();
            }

        } else if (state == EOStateEnum.REJECTED) {
            nexState = EstimateAppraisalEnum.CANCELED.getValue();

        } else if (state == EOStateEnum.CANCELED) {
            nexState = EstimateAppraisalEnum.CANCELED.getValue();

        } else if (state == EOStateEnum.SIGNING) {
            nexState = EstimateAppraisalEnum.PENDING.getValue();

        } else if (state == EOStateEnum.RETURNED) {
            nexState = EstimateAppraisalEnum.REJECTED.getValue();

        } else if (state == EOStateEnum.DRAFT) {
            nexState = EstimateAppraisalEnum.RECALL.getValue();

        } else {
            // policyState = null;
        }
        if (nexState != null) {
            EaStateCommand eaState = EaStateCommand.builder().nextState(nexState).build();
            changeState(companyId, null, estimateAppraisal.getId(), eaState);

            // check estimate team
            if (!estimateAppraisal.getPrNumber().isEmpty()) {
                StaticContextAccessor.getBean(PurchaseRequisitionService.class).updateProcessByEstimateAppraisal(
                        companyId, nexState, estimateAppraisal.getPrNumber());
            }
        }
    }
}
