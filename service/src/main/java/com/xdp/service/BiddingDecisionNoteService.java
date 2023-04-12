package com.xdp.service;

import com.google.gson.Gson;
import com.xdp.bsr.exception.BsrException;
import com.xdp.command.BiddingDecisionNoteCommand;
import com.xdp.command.BiddingDecisionNotePatchUpdateCommand;
import com.xdp.command.BiddingReportCommand;
import com.xdp.command.DecisionCommand;
import com.xdp.dto.BiddingDecisionNoteDto;
import com.xdp.dto.BiddingDecisionNoteListDto;
import com.xdp.dto.BiddingReportDto;
import com.xdp.dto.BiddingReportListDto;
import com.xdp.lib.service.BaseService;
import com.xdp.lib.utils.Constants;
import com.xdp.lib.utils.Loggable;
import com.xdp.lib.utils.MapperUtils;
import com.xdp.lib.utils.StaticContextAccessor;
import com.xdp.model.BiddingDecisionNote;
import com.xdp.model.BiddingReport;
import com.xdp.repository.BiddingDecisionNoteRepository;
import com.xdp.repository.BiddingReportRepository;
import com.xdp.utils.enums.*;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.validation.ConstraintViolation;
import javax.validation.Validation;
import javax.validation.Validator;
import javax.validation.ValidatorFactory;
import java.text.ParseException;
import java.util.*;

@Service
public class BiddingDecisionNoteService extends BaseService<BiddingDecisionNote, String, BiddingDecisionNoteRepository> implements Loggable {

    final HashMap<String, String> CODE_PREFIX = new HashMap<String, String>(){{
        put("HARD_CANCEL", "QĐHUYTHAU_");
        put("SOFT_CANCEL", "QĐĐTL_");
    }};

    public BiddingDecisionNoteService(BiddingDecisionNoteRepository repository) {
        super(repository);
    }

    @Transactional(readOnly = true)
    public Page<BiddingDecisionNoteListDto> filter(Long companyId, String userId, Pageable pageable) throws ParseException {
        Page<BiddingDecisionNote> paged;
        List<BiddingDecisionNoteListDto> dto;
        paged = repository.filter(companyId, null, null, null, null, null, null, pageable);
        dto = MapperUtils.map(paged.getContent(), BiddingDecisionNoteListDto.class);
        return new PageImpl<>(dto, pageable, paged.getTotalElements());
    }

    private String genericCode(Long companyId, String type) {
        BiddingDecisionNote biddingDecisionNote = repository.findTopByCompanyIdAndTypeAndStatusOrderByCreateDateDesc(companyId, type, Constants.ENTITY_ACTIVE);
        Integer numb = 1;
        if (biddingDecisionNote != null && biddingDecisionNote.getCode() != null) {
            numb = Integer.valueOf(biddingDecisionNote.getCode().split("_")[1]);
            numb += 1;
        }
        return String.format("%s%03d", CODE_PREFIX.get(type), numb);
    }

    @Transactional
    public BiddingDecisionNoteDto create(Long companyId, String actorId, BiddingDecisionNoteCommand command) throws Exception {
        BiddingDecisionNote biddingDecisionNote = MapperUtils.map(command, BiddingDecisionNote.class);

        // kiểm tra, nếu đã có biên bản đang ở các trạng thái available khác thì ko cho tạo mới
        List<String> availableStates = List.of(
                BiddingDecisionNoteStateEnum.NEW.getValue(),
                BiddingDecisionNoteStateEnum.RECALL.getValue(),
                BiddingDecisionNoteStateEnum.APPROVED.getValue(),
                BiddingDecisionNoteStateEnum.PENDING.getValue());

        Boolean exist = repository.existsByCompanyIdAndBiddingPackageCodeAndTypeAndStateInAndStatus(companyId,
                biddingDecisionNote.getBiddingPackageCode(), biddingDecisionNote.getType(), availableStates, Constants.ENTITY_ACTIVE);

        if (exist) {
            throw new BsrException(400, "decision-note-state-not-available-or-duplicated");
        }

        biddingDecisionNote.setCode(genericCode(companyId, command.getType()));
        biddingDecisionNote.setDecisions(new Gson().toJson(command.getDecisions()));
        biddingDecisionNote.setChangeContent(new Gson().toJson(command.getChangeContent()));
        biddingDecisionNote.setState(BiddingDecisionNoteStateEnum.NEW.getValue());
        biddingDecisionNote.setCompanyId(companyId);
        biddingDecisionNote.setCreateBy(actorId);
        biddingDecisionNote.setUpdateBy(actorId);

        if (command.getPartNumbers() != null) {
            String partNumbers = ";" + String.join(";", command.getPartNumbers()) + ";";
            biddingDecisionNote.setPartNumbers(partNumbers);
        }

//        if (Objects.equals(command.getType(), BiddingDecisionNoteTypeEnum.HARD_CANCEL.getValue())) {
//            //
//        }

        biddingDecisionNote = repository.save(biddingDecisionNote);

        return MapperUtils.map(biddingDecisionNote, BiddingDecisionNoteDto.class);
    }

    @Transactional
    public BiddingDecisionNoteDto update(Long companyId, String actorId, String id, BiddingDecisionNoteCommand command) {
        BiddingDecisionNote biddingDecisionNote = repository.findById(id).orElseThrow(() -> new BsrException(400, "not-found"));

        biddingDecisionNote.setDecisions(new Gson().toJson(command.getDecisions()));
        biddingDecisionNote.setChangeContent(new Gson().toJson(command.getChangeContent()));
        biddingDecisionNote.setPropose(command.getPropose());
        biddingDecisionNote.setReason(command.getReason());

        biddingDecisionNote.setBasedOn(command.getBasedOn());
        biddingDecisionNote.setEvaluationResult(command.getEvaluationResult());
        biddingDecisionNote.setSuggest(command.getSuggest());

        if (command.getPartNumbers() != null) {
            String partNumbers = ";" + String.join(";", command.getPartNumbers()) + ";";
            biddingDecisionNote.setPartNumbers(partNumbers);

        } else {
            biddingDecisionNote.setPartNumbers(null);
        }

//        if (Objects.equals(command.getType(), BiddingDecisionNoteTypeEnum.HARD_CANCEL.getValue())) {
//            //
//        }

        biddingDecisionNote = repository.save(biddingDecisionNote);

        return MapperUtils.map(biddingDecisionNote, BiddingDecisionNoteDto.class);
    }

    @Transactional
    public BiddingDecisionNoteDto detail(Long companyId, String actorId, String id) {
        BiddingDecisionNote biddingDecisionNote = repository.findById(id).orElseThrow(() -> new BsrException(400, "not-found"));

        return MapperUtils.map(biddingDecisionNote, BiddingDecisionNoteDto.class);
    }

    @Transactional
    public BiddingDecisionNote changeState(Long companyId, String actorId, String id, String state) {
        BiddingDecisionNote biddingDecisionNote = repository.findById(id).orElseThrow(() -> new BsrException(400, "not-found"));
        //@@@FIXME: check state
        biddingDecisionNote.setState(state);
        biddingDecisionNote = repository.save(biddingDecisionNote);

        // thực hiện cập nhật hủy 1 phần, 2 phần, hủy toàn phần
        if (Objects.equals(state, BiddingDecisionNoteStateEnum.APPROVED.getValue())) {
            List<String> partCodes = null;
            if (Objects.equals(biddingDecisionNote.getType(), BiddingDecisionNoteTypeEnum.HARD_CANCEL.getValue())) {
                partCodes = List.of("all");

            } else {
                partCodes = Arrays.asList(biddingDecisionNote.getPartNumbers().substring(1, biddingDecisionNote.getPartNumbers().length() - 1).split(";"));
            }

            StaticContextAccessor.getBean(BiddingPackageService.class).cancelPartOf(companyId, actorId,
                    biddingDecisionNote.getBiddingPackageCode(), partCodes);
        }

        return biddingDecisionNote;
    }

    public void handleEOffice(Long companyId, String id, EOStateEnum state, String reason) {
        BiddingDecisionNote biddingDecisionNote = repository.findById(id).orElseThrow(() -> new BsrException(400, "not-found"));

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
            changeState(companyId, null, biddingDecisionNote.getId(), nexState);
        }
    }

    @Transactional
    public BiddingDecisionNoteDto patchUpdate(Long companyId, String actorId, String id, BiddingDecisionNotePatchUpdateCommand command) {
        BiddingDecisionNote biddingDecisionNote = repository.findById(id).orElseThrow(() -> new BsrException(400, "not-found"));

        if (command.getSentEmailVendors() != null) {
            String sentEmailVendors = ";" + String.join(";", command.getSentEmailVendors()) + ";";
            biddingDecisionNote.setSentEmailVendors(sentEmailVendors);

        } else {
            biddingDecisionNote.setSentEmailVendors(null);
        }

        biddingDecisionNote = repository.save(biddingDecisionNote);

        return MapperUtils.map(biddingDecisionNote, BiddingDecisionNoteDto.class);
    }
}
