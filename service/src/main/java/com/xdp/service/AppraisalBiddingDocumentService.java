package com.xdp.service;

import com.xdp.bsr.exception.BsrException;
import com.xdp.command.AppraisalBiddingDocumentCreateCommand;
import com.xdp.command.BiddingDocumentCreateCommand;
import com.xdp.dto.AppraisalBiddingDocumentDto;
import com.xdp.dto.BiddingDocumentPartDto;
import com.xdp.lib.service.BaseService;
import com.xdp.lib.utils.Loggable;
import com.xdp.lib.utils.MapperUtils;
import com.xdp.model.AppraisalBiddingDocument;
import com.xdp.model.BiddingDocument;
import com.xdp.model.BiddingDocumentPart;
import com.xdp.repository.AppraisalBiddingDocumentRepository;
import com.xdp.repository.BiddingDocumentPartRepository;
import com.xdp.utils.constant.Constants;
import com.xdp.utils.enums.VspStateEnum;
import lombok.extern.log4j.Log4j2;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Set;


@Service
@Log4j2
public class AppraisalBiddingDocumentService extends BaseService<AppraisalBiddingDocument, String, AppraisalBiddingDocumentRepository> implements Loggable {

    private final StateService stateService;

    public AppraisalBiddingDocumentService(AppraisalBiddingDocumentRepository repository, StateService stateService) {
        super(repository);
        this.stateService = stateService;
    }

    @Transactional
    public AppraisalBiddingDocument createAppraisalBiddingDocument(Long cid, String uid, AppraisalBiddingDocumentCreateCommand command) {
        Optional<AppraisalBiddingDocument> check = repository.getByBiddingCodeAndBiddingDocumentCode(command.getBiddingCode(), command.getBiddingDocumentCode());

        if (check.isPresent()){
            throw new BsrException(400, "appraisal_bidding_document_is_exist");
        }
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
                .build();

        return repository.save(appraisalBiddingDocument);

    }

    @Transactional
    public AppraisalBiddingDocument updateAppraisalBiddingDocument(Long cid, String uid, String id, AppraisalBiddingDocumentCreateCommand command) {
        Optional<AppraisalBiddingDocument> check = repository.findById(id);

        if (check.isEmpty()){
            throw new BsrException(400, "appraisal_bidding_document_is_not_exist");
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


    public AppraisalBiddingDocumentDto getOneBiddingDocument(String id){
        AppraisalBiddingDocumentDto result;
        Optional<AppraisalBiddingDocument> check = repository.findById(id);
        if (check.isEmpty()){
            throw new BsrException(400,"not-found");
        }
        result = MapperUtils.map(check, AppraisalBiddingDocumentDto.class);
        result.setDecisionId(List.of(check.get().getDecisionId().split(";")));
        result.setLegalGround(List.of(check.get().getLegalGround().split(";")));
        result.setBiddingDocumentContent(List.of(check.get().getBiddingDocumentContent().split(";")));
        result.setEmployee(List.of(check.get().getEmployee().split(";")));
        return result;
    }
}
