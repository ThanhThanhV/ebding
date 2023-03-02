package com.xdp.service;

import com.xdp.bsr.exception.BsrException;
import com.xdp.command.AppraisalBuyerCommand;
import com.xdp.command.AppraisalVendorCommand;
import com.xdp.command.ClarifyBiddingDocumentCreateCommand;
import com.xdp.dto.ClarifyBiddingDocumentDto;
import com.xdp.lib.service.BaseService;
import com.xdp.lib.utils.Loggable;
import com.xdp.lib.utils.MapperUtils;
import com.xdp.model.ClarifyBiddingDocument;
import com.xdp.repository.ClarifyBiddingDocumentRepository;
import com.xdp.utils.constant.Constants;
import com.xdp.utils.enums.ClarifyDocumentEnum;
import lombok.extern.log4j.Log4j2;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;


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
                .state(ClarifyDocumentEnum.NEW.getValue())
                .build();
        return repository.save(clarifyBiddingDocument);
    }

    @Transactional
    public ClarifyBiddingDocument updateClarifyVendor(Long cid, String uid, String id, ClarifyBiddingDocumentCreateCommand command) {
        Optional<ClarifyBiddingDocument> check;
        if (command.getType().equals(Constants.HSDT)) {
            check = repository.findByIdAndTypeAndStateIn(id, command.getType(), Set.of(ClarifyDocumentEnum.PENDING.getValue(), ClarifyDocumentEnum.RECIEVE.getValue()));
        } else if (command.getType().equals(Constants.HSMT) || command.getType().equals(Constants.HSYC)) {
            check = repository.findByIdAndTypeAndStateIsNull(id, command.getType());
        } else check = null;

        if (check.isEmpty()) {
            throw new BsrException(400, "clarify_vendor_is_not_exist");
        }

        ClarifyBiddingDocument clarifyBiddingDocument = check.get();
        //nếu là HSMT thì thực hiện sửa câu hỏi
        if (clarifyBiddingDocument.getType().equals(Constants.HSMT) || clarifyBiddingDocument.getType().equals(Constants.HSYC)) {
            clarifyBiddingDocument.setQuestion(command.getQuestion());
            clarifyBiddingDocument.setRequiredLocationDocument(command.getRequiredLocationDocument());
        }//nếu là HSDT thì thực hiện sửa câu trả lời
        else if (clarifyBiddingDocument.getType().equals(Constants.HSDT)) {
            clarifyBiddingDocument.setAnswer(command.getAnswer());
            clarifyBiddingDocument.setNote(command.getNote());
            clarifyBiddingDocument.setState(ClarifyDocumentEnum.PENDING.getValue());
        }

        return repository.save(clarifyBiddingDocument);
    }

    @Transactional
    public ClarifyBiddingDocument updateClarifyBuyer(Long cid, String uid, String id, ClarifyBiddingDocumentCreateCommand command) {

        Optional<ClarifyBiddingDocument> check;
        if (command.getType().equals(Constants.HSDT)) {
            check = repository.findByIdAndTypeAndStateIn(id, command.getType(), Set.of(ClarifyDocumentEnum.NEW.getValue()));
        } else if (command.getType().equals(Constants.HSMT) || command.getType().equals(Constants.HSYC)) {
            check = repository.findByIdAndTypeAndStateIn(id, command.getType(),
                    Set.of(ClarifyDocumentEnum.RECIEVE.getValue(), ClarifyDocumentEnum.PENDING.getValue(),
                            ClarifyDocumentEnum.REJECT.getValue()));
        } else check = null;

        if (check.isEmpty()) {
            throw new BsrException(400, "clarify_vendor_is_not_exist");
        }

        ClarifyBiddingDocument clarifyBiddingDocument = check.get();
        //nếu là HSMT thì thực hiện sửa câu trả lời
        if (clarifyBiddingDocument.getType().equals(Constants.HSMT) || clarifyBiddingDocument.getType().equals(Constants.HSYC)) {

            StringBuilder sameQuestion = new StringBuilder();
            for (String a : command.getSameQuestion()) {
                sameQuestion.append(a).append(";");
            }

            StringBuilder tags = new StringBuilder();
            Collections.sort(command.getTag());
            for (String a : command.getTag()) {
                tags.append(a).append(";");
            }

            clarifyBiddingDocument.setAnswer(command.getAnswer());
            clarifyBiddingDocument.setNote(command.getNote());
            clarifyBiddingDocument.setTag(String.valueOf(tags));
            clarifyBiddingDocument.setSameQuestion(String.valueOf(sameQuestion));
            //nếu là HSDT thì thực hiện sửa câu hỏi
        } else if (clarifyBiddingDocument.getType().equals(Constants.HSDT)) {
            clarifyBiddingDocument.setQuestion(command.getQuestion());
            clarifyBiddingDocument.setRequiredLocationDocument(command.getRequiredLocationDocument());
        }

        return repository.save(clarifyBiddingDocument);
    }

    @Transactional
    public ClarifyBiddingDocument deleteById(Long cid, String uid, String id) {
        Optional<ClarifyBiddingDocument> check = repository.findByIdAndTypeInAndStateIsNull(id, Set.of(Constants.HSMT, Constants.HSDT, Constants.HSYC));
        if (check.isEmpty()) {
            throw new BsrException(400, "cannot_delete_clarify_bidding_document");
        }
        repository.deleteById(id);
        return new ClarifyBiddingDocument();
    }

    @Transactional
    public String sendFromBuyer(Long cid, String uid, Set<String> ids, String type) {
        //gửi câu hỏi cho vendor
        if (type.equals(Constants.HSDT)) {
            repository.sendQuestion(ClarifyDocumentEnum.PENDING.getValue(), ids);
            return "success";

            //gửi câu trả lời cho vendor
        } else if (type.equals(Constants.HSMT) || type.equals(Constants.HSYC)) {
            repository.sendAnswer(ClarifyDocumentEnum.COMPLETE.getValue(), ids, Set.of(ClarifyDocumentEnum.APPROVED.getValue()));
            return "success";

        } else
            return "fail";
    }

    @Transactional
    public String sendFromVendor(Long cid, String uid, Set<String> ids, String type) {
        //gửi câu trả lời cho buyer
        if (type.equals(Constants.HSDT)) {
            repository.sendAnswer(ClarifyDocumentEnum.COMPLETE.getValue(), ids, Set.of(ClarifyDocumentEnum.PENDING.getValue()));
            return "success";

            //gửi câu hỏi cho buyer
        } else if (type.equals(Constants.HSMT) || type.equals(Constants.HSYC)) {
            repository.sendQuestion(ClarifyDocumentEnum.PENDING.getValue(), ids);
            return "success";
        } else
            return "fail";
    }

    public Page getClarifyVendor(Long cid, String uid, String type, String biddingCode, AppraisalVendorCommand command, String letter, Pageable pageable) {
        Page check;
        check = repository.findByBiddingCodeAndTypeAndVendorId(letter, command.getState(),
                biddingCode, type, command.getVendorId(), pageable);
        return check;
    }

    public Page getClarifyBuyer(Long cid, String uid, String type, String biddingCode, AppraisalBuyerCommand command, String letter, Pageable pageable) {
        Page check;
        List<String> tags = new ArrayList<>(command.getTag());
        Collections.sort(tags);
        check = repository.findByBiddingCodeAndTypeAndStateCheckNull(letter, biddingCode, type,
                command.getState(), command.getVendorId(), tags, command.getSameQuestion(), pageable);
        return check;
    }

    public ClarifyBiddingDocumentDto getClarifyBiddingDocumentById(Long cid, String uid, String id) {
        ClarifyBiddingDocumentDto result;
        Optional<ClarifyBiddingDocument> check = repository.findById(id);
        if (check.isEmpty()) {
            return new ClarifyBiddingDocumentDto();
        }
        result = MapperUtils.map(check.get(), ClarifyBiddingDocumentDto.class);
        if (check.get().getTag() != null) {
            result.setTag(List.of(check.get().getTag().split(";")));
        }
        if (check.get().getSameQuestion() != null) {
            result.setSameQuestion(List.of(check.get().getSameQuestion().split(";")));
        }
        return result;
    }

    @Transactional
    public List<ClarifyBiddingDocument> changeState(Long cid, String uid, Set<String> ids, String state) {
        List<ClarifyBiddingDocument> check = repository.findByIdInAndTypeAndStateIn(ids, Constants.HSMT,
                Set.of(ClarifyDocumentEnum.PENDING.getValue(), ClarifyDocumentEnum.REJECT.getValue(),
                        ClarifyDocumentEnum.SIGNING.getValue(), ClarifyDocumentEnum.RECIEVE.getValue()));
        if (check.isEmpty()) {
            throw new BsrException("400", "bidding_document_is_not_existed");
        }

        boolean states = stateService.checkNextState(Constants.CLARIFY_DOCUMENT, Constants.CLARIFY_DOCUMENT, state);
        if (states) {
            for (ClarifyBiddingDocument i : check) {
                i.setState(state);
            }

        } else {
            throw new BsrException("400", "bidding_document_cannot_change_state");
        }
        return repository.saveAll(check);
    }
}
