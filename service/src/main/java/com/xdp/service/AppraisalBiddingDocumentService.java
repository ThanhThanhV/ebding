package com.xdp.service;

import com.xdp.command.AppraisalBiddingDocumentCreateCommand;
import com.xdp.dto.AppraisalBiddingDocumentDto;
import com.xdp.event.AsyncChangeStateEvent;
import com.xdp.lib.exceptions.BusinessException;
import com.xdp.lib.service.BaseService;
import com.xdp.lib.utils.Loggable;
import com.xdp.lib.utils.MapperUtils;
import com.xdp.model.AppraisalBiddingDocument;
import com.xdp.repository.AppraisalBiddingDocumentRepository;
import com.xdp.utils.constant.BusinessCode;
import com.xdp.utils.constant.Constants;
import com.xdp.utils.constant.ValidationCode;
import com.xdp.utils.enums.EOStateEnum;
import lombok.extern.log4j.Log4j2;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.sql.Timestamp;
import java.util.*;


@Service
@Log4j2
public class AppraisalBiddingDocumentService extends BaseService<AppraisalBiddingDocument, String, AppraisalBiddingDocumentRepository> implements Loggable {

    private final StateService stateService;
    private final ApplicationEventPublisher applicationEventPublisher;

    public AppraisalBiddingDocumentService(AppraisalBiddingDocumentRepository repository, StateService stateService, ApplicationEventPublisher applicationEventPublisher) {
        super(repository);
        this.stateService = stateService;
        this.applicationEventPublisher = applicationEventPublisher;
    }

    @Transactional
    public AppraisalBiddingDocument createAppraisalBiddingDocument(Long cid, String uid, AppraisalBiddingDocumentCreateCommand command) {
        Optional<AppraisalBiddingDocument> check = repository.findByBiddingCodeAndBiddingDocumentIdAndStateIn(command.getBiddingCode(), command.getBiddingDocumentId(), Set.of("NEW", "PENDING", "APPROVED", "REJECT", "RETRIEVE", "ADJUST"));

        if (check.isPresent()) {
            if (check.get().getState().equals("NEW") || check.get().getState().equals("REJECT") || check.get().getState().equals("ADJUST")) {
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
                    .state("NEW")
                    .build();

            return repository.save(appraisalBiddingDocument);
        }
    }

    @Transactional
    public AppraisalBiddingDocument updateAppraisalBiddingDocument(Long cid, String uid, String id, AppraisalBiddingDocumentCreateCommand command) {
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

    public AppraisalBiddingDocumentDto getOneAppraisalBiddingDocument(String id) {
        AppraisalBiddingDocumentDto result;
        Optional<AppraisalBiddingDocument> check = repository.findById(id);
        if (check.isEmpty()) {
            return new AppraisalBiddingDocumentDto();
        }
        if (check.get().getState().equals("CANCELED_EOFFICE")){
            return new AppraisalBiddingDocumentDto();
        }
        result = MapperUtils.map(check.get(), AppraisalBiddingDocumentDto.class);
        result.setDecisionId(List.of(check.get().getDecisionId().split(";")));
        result.setLegalGround(List.of(check.get().getLegalGround().split(";")));
        result.setBiddingDocumentContent(List.of(check.get().getBiddingDocumentContent().split(";")));
        result.setEmployee(List.of(check.get().getEmployee().split(";")));
        return result;
    }

    public List<AppraisalBiddingDocument> getAllAppraisalBiddingDocument(String biddingDocumentId) {
        List<AppraisalBiddingDocument> check = repository.findByBiddingDocumentIdOrderByCreateDateDesc(biddingDocumentId);
        if (check.size() == 0) {
            return new ArrayList<>();
        }
        return check;
    }

    @Transactional
    public AppraisalBiddingDocumentDto changeState(Long cid, String uid, String id, String state) {
        AppraisalBiddingDocumentDto result;
        Optional<AppraisalBiddingDocument> check = repository.findByIdAndStateIn(id,
                Set.of(Constants.NEW, Constants.PENDING, Constants.APPROVED,
                        Constants.REJECT, Constants.RETRIEVE, Constants.ADJUST));
        if (check.isEmpty()) {
            throw new BusinessException(BusinessCode.bidding_document_is_not_existed);
        }
        AppraisalBiddingDocument bidding = check.get();

        boolean states = stateService.checkNextState(Constants.APPRAISAL_BIDDING_DOCUMENT, Constants.APPRAISAL_BIDDING_DOCUMENT, state, bidding.getState());
        if (states) {
            bidding.setState(state);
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
            put("executedAt", new Timestamp((new Date()).getTime()));
        }};
        applicationEventPublisher.publishEvent(new AsyncChangeStateEvent(this, cid, 0, "AsyncChangeStateEvent", changeCmd));

        return result;
    }

    public void handleEOffice(Long companyId, String id, EOStateEnum state, String reason) {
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
}
