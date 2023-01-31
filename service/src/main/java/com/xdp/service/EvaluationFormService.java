package com.xdp.service;

import com.xdp.bsr.exception.BsrException;
import com.xdp.command.EvaluationFormCreateCommand;
import com.xdp.command.EvaluationFormUpdateCommand;
import com.xdp.dto.EvaluationFormDto;
import com.xdp.command.EvaluationFormCriteria;
import com.xdp.lib.exceptions.BusinessException;
import com.xdp.lib.service.BaseService;
import com.xdp.lib.utils.Constants;
import com.xdp.lib.utils.Loggable;
import com.xdp.lib.utils.MapperUtils;
import com.xdp.model.EvaluationForm;
import com.xdp.repository.EvaluationFormRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.text.SimpleDateFormat;
import java.time.Instant;
import java.util.Date;
import java.util.Optional;
import java.util.UUID;

@Service
public class EvaluationFormService extends BaseService<EvaluationForm, String, EvaluationFormRepository> implements Loggable {
    private final StateService stateService;

    public EvaluationFormService(EvaluationFormRepository repository, StateService stateService) {
        super(repository);
        this.stateService = stateService;
    }

    @Transactional
    public EvaluationFormDto create(Long companyId, String actorId, EvaluationFormCreateCommand evaluationFormCreateCommand) {
        boolean isExist = repository.existsByCompanyIdAndBiddingCodeAndStatus
                (companyId, evaluationFormCreateCommand.getBiddingCode(), Constants.ENTITY_ACTIVE);
        if (isExist) {
            throw new BusinessException("bidding_package_has_evaluation_form");
        }
        EvaluationForm evaluationForm = EvaluationForm.builder()
                .companyId(companyId)
                .code(generateCode())
                .name(evaluationFormCreateCommand.getName())
                .biddingCode(evaluationFormCreateCommand.getBiddingCode())
                .biddingMethod(evaluationFormCreateCommand.getBiddingMethod())
                .biddingType(evaluationFormCreateCommand.getBiddingType())
                .createBy(actorId)
                .build();

        return MapperUtils.map(repository.save(evaluationForm), EvaluationFormDto.class);
    }

    @Transactional
    public EvaluationFormDto update(Long companyId, String actorId, String id, EvaluationFormUpdateCommand command) {
        Optional<EvaluationForm> evaluationFormOptional = repository.findByCompanyIdAndIdAndStatus
                (companyId, id, Constants.ENTITY_ACTIVE);
        if (evaluationFormOptional.isEmpty()) {
            throw new BusinessException("evaluation_form_not_found");
        }
        EvaluationForm evaluationForm = evaluationFormOptional.get();
        if (!evaluationForm.getBiddingCode().equals(command.getBiddingCode())) {
            boolean isExist = repository.existsByCompanyIdAndBiddingCodeAndStatus
                    (companyId, command.getBiddingCode(), Constants.ENTITY_ACTIVE);
            if (isExist) {
                throw new BusinessException("bidding_package_has_evaluation_form");
            }
        }
        evaluationForm.setBiddingCode(command.getBiddingCode());
        evaluationForm.setBiddingMethod(command.getBiddingMethod());
        evaluationForm.setName(command.getName());
        evaluationForm.setUpdateBy(actorId);
        evaluationForm.setModifiedDate(Date.from(Instant.now()));
        return MapperUtils.map(repository.save(evaluationForm), EvaluationFormDto.class);
    }


    private String generateCode() {
        Date now = Date.from(Instant.now());
        return "MDG_" + now.getTime();
    }

    public Page filterEvaluationForm(Long cid, String uid, EvaluationFormCriteria criteria, String letter, Pageable pageable) {

        SimpleDateFormat formatter = new SimpleDateFormat("yyyy-MM-dd");
        Date start;
        Date end;
        try {
            if (criteria.getStart() == null) {
                start = new SimpleDateFormat("yyyy-MM-dd").parse("1980-12-12");
            } else {
                start = new SimpleDateFormat("yyyy-MM-dd").parse(formatter.format(criteria.getStart()));
            }
            if (criteria.getEnd() == null) {
                end = new SimpleDateFormat("yyyy-MM-dd").parse("4000-12-12");
            } else {
                end = new SimpleDateFormat("yyyy-MM-dd").parse(formatter.format(criteria.getEnd()));
            }
        } catch (java.text.ParseException ex) {
            throw new BusinessException(ex.getMessage());
        }
        if (criteria.getState().size() == 0) {
            criteria.setState(null);
        }
        if (criteria.getCreateBy().size() == 0) {
            criteria.setCreateBy(null);
        }
        if (criteria.getBiddingCode().size() == 0) {
            criteria.setBiddingCode(null);
        }


        Page list = repository.filter(
                letter, start, end,
                criteria.getBiddingCode(), criteria.getCreateBy(),
                criteria.getState(), pageable);
        return list;
    }

    public EvaluationForm getOneEvaluationForm(Long cid, String uid, String id) {
        EvaluationForm result;

        Optional<EvaluationForm> biddingDocumentOptional = repository.findById(id);

        if (biddingDocumentOptional.isEmpty()) {
            throw new BsrException(400, "evaluation_form_not_found");
        }
        result = biddingDocumentOptional.get();
        return result;
    }
}
