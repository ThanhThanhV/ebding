package com.xdp.service;

import com.xdp.command.AppraisalBiddingDocumentCreateCommand;
import com.xdp.dto.AppraisalBiddingDocumentDto;
import com.xdp.event.AsyncChangeStateEvent;
import com.xdp.lib.dto.RequestContext;
import com.xdp.lib.exceptions.BusinessException;
import com.xdp.lib.service.BaseService;

import com.xdp.lib.utils.MapperUtils;
import com.xdp.model.*;
import com.xdp.repository.AppraisalBiddingDocumentRepository;
import com.xdp.repository.DataProcessAutoCallRepo;
import com.xdp.utils.MapUtils;
import com.xdp.utils.constant.BusinessCode;
import com.xdp.utils.constant.Constants;
import com.xdp.utils.constant.ValidationCode;
import com.xdp.utils.enums.EOStateEnum;
import com.xdp.workflow.sdk.service.WorkflowService;
import io.vertx.core.json.JsonObject;
import lombok.extern.slf4j.Slf4j;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.sql.Timestamp;
import java.time.Instant;
import java.util.*;
import java.util.regex.Pattern;
import java.util.stream.Collectors;


@Service
@Slf4j
public class AppraisalBiddingDocumentService extends BaseService<AppraisalBiddingDocument, Long, AppraisalBiddingDocumentRepository>  {

    private final StateService stateService;
    private final ApplicationEventPublisher applicationEventPublisher;

    private final DataProcessAutoCallRepo dataProcessAutoCallRepo;
    private final WorkflowService workflowService;

    public AppraisalBiddingDocumentService(AppraisalBiddingDocumentRepository repository, StateService stateService, ApplicationEventPublisher applicationEventPublisher, DataProcessAutoCallRepo dataProcessAutoCallRepo, WorkflowService workflowService) {
        super(repository);
        this.stateService = stateService;
        this.applicationEventPublisher = applicationEventPublisher;
        this.dataProcessAutoCallRepo = dataProcessAutoCallRepo;
        this.workflowService = workflowService;
    }

    @Transactional
    public AppraisalBiddingDocument createAppraisalBiddingDocument(Long cid, String uid, AppraisalBiddingDocumentCreateCommand command) {
        Optional<AppraisalBiddingDocument> check = repository.findByBiddingCodeAndBiddingDocumentIdAndPpStateIn(command.getBiddingCode(), command.getBiddingDocumentId(), Set.of("NEW", "PENDING", "APPROVED", "REJECT", "RETRIEVE", "ADJUST"));

        if (check.isPresent()) {
            if (check.get().getPpState().equals("NEW") || check.get().getPpState().equals("REJECT") || check.get().getPpState().equals("ADJUST")) {
                return updateAppraisalBiddingDocument(cid, uid, check.get().getId(), command);
            } else {
                throw new BusinessException(BusinessCode.appraisal_bidding_document_can_not_update);
            }
        } else {
            AppraisalBiddingDocument appraisalBiddingDocument;

            StringBuilder decisions = new StringBuilder();
            for (String a : command.getDecisionId()) {
                decisions.append(a).append(";");
            }

            StringBuilder legalGround = new StringBuilder();
            for (String a : command.getLegalGround()) {
                legalGround.append(a).append(";");
            }

            StringBuilder biddingDocumentContent = new StringBuilder();
            for (String a : command.getBiddingDocumentContent()) {
                biddingDocumentContent.append(a).append(";");
            }

            StringBuilder employee = new StringBuilder();
            for (String a : command.getEmployee()) {
                employee.append(a).append(";");
            }
            appraisalBiddingDocument = AppraisalBiddingDocument.builder()
                    .biddingCode(command.getBiddingCode())
                    .biddingName(command.getBiddingName())
                    .companyId(cid)
                    .createBy(uid)
                    .biddingDocumentId(command.getBiddingDocumentId())
                    .biddingDocumentCode(command.getBiddingDocumentCode())
                    .decisionId(String.valueOf(decisions))
                    .legalGround(String.valueOf(legalGround))
                    .legalGroundOpinion(command.getLegalGroundOpinion())
                    .biddingDocumentContent(String.valueOf(biddingDocumentContent))
                    .biddingDocumentContentOpinion(command.getBiddingDocumentContentOpinion())
                    .opinionOther(command.getOpinionOther())
                    .opinionOtherContent(command.getOpinionOtherContent())
                    .biddingDocumentContentComment(command.getBiddingDocumentContentComment())
                    .accept(command.getAccept())
                    .employee(String.valueOf(employee))
                    .ppState("NEW")
                    .build();

            AppraisalBiddingDocument appraisalBiddingDocumentSaved = repository.save(appraisalBiddingDocument);
            String entityName = Pattern.compile("(?=\\p{Upper})").splitAsStream(
                    AppraisalBiddingDocument.class.getSimpleName()).map(String::toLowerCase).collect(Collectors.joining("_"));
            Map<String, Object> variables = MapUtils.processMapperData(JsonObject.mapFrom(appraisalBiddingDocumentSaved).getMap());
            workflowService.startRequest(RequestContext.of(cid, uid),appraisalBiddingDocumentSaved.getId(), entityName, entityName, appraisalBiddingDocument.getBiddingName(), variables);
            return appraisalBiddingDocument;
        }
    }

    @Transactional
    public AppraisalBiddingDocument updateAppraisalBiddingDocument(Long cid, String uid, Long id, AppraisalBiddingDocumentCreateCommand command) {
        Optional<AppraisalBiddingDocument> check = repository.findById(id);

        if (check.isEmpty()) {
            throw new BusinessException(BusinessCode.appraisal_bidding_document_is_not_exist);
        }
        AppraisalBiddingDocument appraisalBiddingDocument = check.get();

        StringBuilder decisions = new StringBuilder();
        for (String a : command.getDecisionId()) {
            decisions.append(a).append(";");
        }

        StringBuilder legalGround = new StringBuilder();
        for (String a : command.getLegalGround()) {
            legalGround.append(a).append(";");
        }

        StringBuilder biddingDocumentContent = new StringBuilder();
        for (String a : command.getBiddingDocumentContent()) {
            biddingDocumentContent.append(a).append(";");
        }

        StringBuilder employee = new StringBuilder();
        for (String a : command.getEmployee()) {
            employee.append(a).append(";");
        }
        appraisalBiddingDocument.setDecisionId(String.valueOf(decisions));
        appraisalBiddingDocument.setLegalGround(String.valueOf(legalGround));
        appraisalBiddingDocument.setLegalGroundOpinion(command.getLegalGroundOpinion());
        appraisalBiddingDocument.setBiddingDocumentContent(String.valueOf(biddingDocumentContent));
        appraisalBiddingDocument.setBiddingDocumentContentOpinion(command.getBiddingDocumentContentOpinion());
        appraisalBiddingDocument.setOpinionOther(command.getOpinionOther());
        appraisalBiddingDocument.setOpinionOtherContent(command.getOpinionOtherContent());
        appraisalBiddingDocument.setBiddingDocumentContentComment(command.getBiddingDocumentContentComment());
        appraisalBiddingDocument.setAccept(command.getAccept());
        appraisalBiddingDocument.setEmployee(String.valueOf(employee));

        return repository.save(appraisalBiddingDocument);
    }

    public AppraisalBiddingDocumentDto getOneAppraisalBiddingDocument(Long id) {
        AppraisalBiddingDocumentDto result;
        Optional<AppraisalBiddingDocument> check = repository.findById(id);
        if (check.isEmpty()) {
            return new AppraisalBiddingDocumentDto();
        }
        if (check.get().getPpState().equals("CANCELED_EOFFICE")){
            return new AppraisalBiddingDocumentDto();
        }
        result = MapperUtils.map(check.get(), AppraisalBiddingDocumentDto.class);
        result.setDecisionId(List.of(check.get().getDecisionId().split(";")));
        result.setLegalGround(List.of(check.get().getLegalGround().split(";")));
        result.setBiddingDocumentContent(List.of(check.get().getBiddingDocumentContent().split(";")));
        result.setEmployee(List.of(check.get().getEmployee().split(";")));
        result.buildConfigWorkflow();
        return result;
    }

    public List<AppraisalBiddingDocument> getAllAppraisalBiddingDocument(Long biddingDocumentId) {
        List<AppraisalBiddingDocument> check = repository.findByBiddingDocumentIdOrderByCreateDateDesc(biddingDocumentId);
        if (check.size() == 0) {
            return new ArrayList<>();
        }
        return check;
    }

    @Transactional
    public AppraisalBiddingDocumentDto changeState(Long cid, String uid, Long id, String state) {
        AppraisalBiddingDocumentDto result;
        Optional<AppraisalBiddingDocument> check = repository.findByIdAndPpStateIn(id,
                Set.of(Constants.NEW, Constants.PENDING, Constants.APPROVED,
                        Constants.REJECT, Constants.RETRIEVE, Constants.ADJUST));
        if (check.isEmpty()) {
            throw new BusinessException(BusinessCode.bidding_document_is_not_existed);
        }
        AppraisalBiddingDocument bidding = check.get();

        boolean states = stateService.checkNextState(Constants.APPRAISAL_BIDDING_DOCUMENT, Constants.APPRAISAL_BIDDING_DOCUMENT, state, bidding.getPpState());
        if (states) {
            bidding.setPpState(state);
        } else {
            throw new BusinessException(BusinessCode.bidding_document_cannot_change_state);
        }
        repository.save(bidding);
        result = MapperUtils.map(check, AppraisalBiddingDocumentDto.class);
        result.setDecisionId(List.of(bidding.getDecisionId().split(";")));
        result.setLegalGround(List.of(bidding.getLegalGround().split(";")));
        result.setBiddingDocumentContent(List.of(bidding.getBiddingDocumentContent().split(";")));
        result.setEmployee(List.of(bidding.getEmployee().split(";")));

        HashMap<String, Object> changeCmd = new HashMap<>() {{
            put("refType", AppraisalBiddingDocument.class.getSimpleName());
            put("refId", id);
            put("state", state);
            put("executedPerson", bidding.getCreateBy());
            put("executedAt", Instant.now());
        }};
        applicationEventPublisher.publishEvent(new AsyncChangeStateEvent(this, cid, 0, "AsyncChangeStateEvent", changeCmd));

        return result;
    }

    public void handleEOffice(Long companyId, Long id, EOStateEnum state, String reason) {
        AppraisalBiddingDocument appraisalBiddingDocument = repository.findById(id).orElseThrow(() -> new BusinessException(ValidationCode.not_found));

        String nexState = null;
        if (state == EOStateEnum.APPROVED) {
            if (Objects.equals(appraisalBiddingDocument.getAccept(), "true")) {
                nexState = Constants.APPROVED;
            } else {
                nexState = Constants.ADJUST;
            }

        } else if (state == EOStateEnum.REJECTED) {
            nexState = Constants.CANCELED_EOFFICE;

        } else if (state == EOStateEnum.CANCELED) {
            nexState = Constants.CANCELED_EOFFICE;

        } else if (state == EOStateEnum.SIGNING) {
            nexState = Constants.PENDING;

        } else if (state == EOStateEnum.RETURNED) {
            nexState = Constants.REJECT;

        } else if (state == EOStateEnum.DRAFT) {
            nexState = Constants.RETRIEVE;

        } else {
            // policyState = null;
        }
        if (nexState != null) {
            changeState(companyId, null, appraisalBiddingDocument.getId(), nexState);
        }
    }

    public void checkLogError(String data , String error) {
        var dataProcess = new DataProcessAutoCall();
        dataProcess.setData(data);
        dataProcess.setError(error);
        dataProcessAutoCallRepo.save(dataProcess);
    }

    public void syncWaiting( Long cid , String uid , Map<String , Object> req) {
        syncStage(cid , uid , Constants.PENDING , req); // 2 chờ phê duyệt
    }

    public void syncReject( Long cid , String uid , Map<String , Object> req) {
        syncStage(cid , uid , Constants.REJECT, req); // từ chối
    }

    public void syncApprove( Long cid , String uid , Map<String , Object> req) {
        syncStage(cid , uid , Constants.APPROVED , req); // 3 phê duyệt
    }

    public void syncCancel( Long cid , String uid , Map<String , Object> req) {
        syncStage(cid , uid , Constants.CANCELED , req); // 3 phê duyệt
    }

    public void syncStage(Long cid , String uid , String stage , Map<String , Object> req) {
        if(req.get("processInstanceId") == null){
            throw new BusinessException("ProcessInstanceId không tồn tại");
        }
        var pr = repository.findByCompanyIdAndStatusAndId(cid, Constants.ENTITY_ACTIVE, Long.parseLong(req.get("processInstanceId").toString())).orElse(new AppraisalBiddingDocument());
        if(pr.isNew()){
            throw new BusinessException("Không tìm thấy yêu cầu");
        }
        pr.setPpState(stage);
        repository.save(pr);
    }
}
