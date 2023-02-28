package com.xdp.service;

import com.xdp.bsr.exception.BsrException;
import com.xdp.command.AppraisalBiddingDocumentCreateCommand;
import com.xdp.command.ClarifyBiddingDocumentCreateCommand;
import com.xdp.dto.AppraisalBiddingDocumentDto;
import com.xdp.lib.service.BaseService;
import com.xdp.lib.utils.Loggable;
import com.xdp.lib.utils.MapperUtils;
import com.xdp.model.AppraisalBiddingDocument;
import com.xdp.model.ClarifyBiddingDocument;
import com.xdp.repository.ClarifyBiddingDocumentRepository;
import com.xdp.utils.constant.Constants;
import lombok.extern.log4j.Log4j2;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Set;


@Service
@Log4j2
public class ClarifyBiddingDocumentService extends BaseService<ClarifyBiddingDocument, String, ClarifyBiddingDocumentRepository> implements Loggable {

    private final StateService stateService;

    public ClarifyBiddingDocumentService(ClarifyBiddingDocumentRepository repository, StateService stateService) {
        super(repository);
        this.stateService = stateService;
    }

    @Transactional
    public ClarifyBiddingDocument createClarify(Long cid, String uid, ClarifyBiddingDocumentCreateCommand command) {

        ClarifyBiddingDocument clarifyBiddingDocument = ClarifyBiddingDocument.builder()
                .type(command.getType())
                .companyId(cid)
                .createBy(uid)
                .biddingCode(command.getBiddingCode())
                .biddingName(command.getBiddingName())
                .bidSubmissionDate(command.getBidSubmissionDate())
                .requiredLocationDocument(command.getRequiredLocationDocument())
                .question(command.getQuestion())
                .vendorId(command.getVendorId())
                .build();
        return repository.save(clarifyBiddingDocument);
    }

    @Transactional
    public ClarifyBiddingDocument updateClarifyVendor(Long cid, String uid, String id, ClarifyBiddingDocumentCreateCommand command) {
        Optional<ClarifyBiddingDocument> check;
        if (command.getType().equals("HSDT")) {
            check = repository.findByIdAndTypeAndStateIn(id, command.getType(), Set.of("NEW"));
        } else if (command.getType().equals("HSMT") || command.getType().equals("HSYC")) {
            check = repository.findByIdAndTypeAndStateIsNull(id, command.getType());
        } else check = null;

        if (check.isEmpty()) {
            throw new BsrException("clarify_vendor_is_not_exist");
        }


        ClarifyBiddingDocument clarifyBiddingDocument = check.get();
        //nếu là HSMT thì thực hiện sửa câu hỏi
        if (clarifyBiddingDocument.getType().equals("HSMT") || clarifyBiddingDocument.getType().equals("HSYC")) {
            clarifyBiddingDocument.setQuestion(command.getQuestion());
            clarifyBiddingDocument.setRequiredLocationDocument(command.getRequiredLocationDocument());
        }//nếu là HSDT thì thực hiện sửa câu trả lời
        else if (clarifyBiddingDocument.getType().equals("HSDT")) {
            clarifyBiddingDocument.setAnswer(command.getAnswer());
            clarifyBiddingDocument.setNote(command.getNote());
        }

        return repository.save(clarifyBiddingDocument);
    }

    @Transactional
    public ClarifyBiddingDocument updateClarifyBuyer(Long cid, String uid, String id, ClarifyBiddingDocumentCreateCommand command) {

        Optional<ClarifyBiddingDocument> check;
        if (command.getType().equals("HSDT")) {
            check = repository.findByIdAndTypeAndStateIsNull(id, command.getType());
        } else if (command.getType().equals("HSMT") || command.getType().equals("HSYC")) {
            check = repository.findByIdAndTypeAndStateIn(id, command.getType(), Set.of("NEW"));
        } else check = null;

        if (check.isEmpty()) {
            throw new BsrException("clarify_vendor_is_not_exist");
        }



        ClarifyBiddingDocument clarifyBiddingDocument = check.get();
        //nếu là HSMT thì thực hiện sửa câu trả lời
        if (clarifyBiddingDocument.getType().equals("HSMT") || clarifyBiddingDocument.getType().equals("HSYC")) {

            StringBuilder sameQuestion = new StringBuilder();
            for (String a : command.getSameQuestion()) {
                sameQuestion.append(a).append(";");
            }

            StringBuilder tags = new StringBuilder();
            for (String a : command.getTag()) {
                tags.append(a).append(";");
            }

            clarifyBiddingDocument.setAnswer(command.getAnswer());
            clarifyBiddingDocument.setNote(command.getNote());
            clarifyBiddingDocument.setTag(String.valueOf(tags));
            clarifyBiddingDocument.setSameQuestion(String.valueOf(sameQuestion));
        //nếu là HSDT thì thực hiện sửa câu hỏi
        } else if (clarifyBiddingDocument.getType().equals("HSDT")) {
            clarifyBiddingDocument.setQuestion(command.getQuestion());
            clarifyBiddingDocument.setRequiredLocationDocument(command.getRequiredLocationDocument());
        }

        return repository.save(clarifyBiddingDocument);
    }

    public void deleteById(Long cid, String uid, String id){
        Optional<ClarifyBiddingDocument> check = repository.findByIdAndTypeInAndStateIsNull(id, Set.of("HSMT","HSDT","HSYC"));
        if (check.isEmpty()){
            throw new BsrException(400, "cannot_delete_clarify_bidding_document");
        }
        repository.deleteById(id);
    }

//    @Transactional
//    public AppraisalBiddingDocumentDto changeState(Long cid, String uid, String id, String state) {
//        AppraisalBiddingDocumentDto result;
//        Optional<AppraisalBiddingDocument> check = repository.findByIdAndStateIn(id,
//                Set.of(Constants.NEW, Constants.PENDING, Constants.APPROVED,
//                        Constants.REJECT, Constants.RETRIEVE, Constants.ADJUST));
//        if (check.isEmpty()) {
//            throw new BsrException("400", "bidding_document_is_not_existed");
//        }
//        AppraisalBiddingDocument bidding = check.get();
//
//        boolean states = stateService.checkNextState(Constants.APPRAISAL_BIDDING_DOCUMENT, Constants.APPRAISAL_BIDDING_DOCUMENT, state);
//        if (states) {
//            bidding.setState(state);
//        } else {
//            throw new BsrException("400", "bidding_document_cannot_change_state");
//        }
//        repository.save(bidding);
//        result = MapperUtils.map(check, AppraisalBiddingDocumentDto.class);
//        result.setDecisionId(List.of(bidding.getDecisionId().split(";")));
//        result.setLegalGround(List.of(bidding.getLegalGround().split(";")));
//        result.setBiddingDocumentContent(List.of(bidding.getBiddingDocumentContent().split(";")));
//        result.setEmployee(List.of(bidding.getEmployee().split(";")));
//        return result;
//    }
}
