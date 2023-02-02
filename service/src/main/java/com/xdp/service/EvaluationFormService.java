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
import com.xdp.utils.enums.EvaluationFormStateEnum;
import org.apache.commons.lang.StringUtils;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.text.SimpleDateFormat;
import java.time.Instant;
import java.util.*;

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
                .biddingName(evaluationFormCreateCommand.getBiddingName())
                .biddingMethod(evaluationFormCreateCommand.getBiddingMethod())
                .biddingType(evaluationFormCreateCommand.getBiddingType())
                .state(EvaluationFormStateEnum.NEW.getValue())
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
        List<String> validState = List.of(EvaluationFormStateEnum.NEW.getValue(),
                EvaluationFormStateEnum.UNCONFIRMED.getValue());
        if(!validState.contains(evaluationForm.getState())){
            throw new BusinessException("evaluation_form_state_invalid");
        }
        if (!evaluationForm.getBiddingCode().equals(command.getBiddingCode())) {
            boolean isExist = repository.existsByCompanyIdAndBiddingCodeAndStatus
                    (companyId, command.getBiddingCode(), Constants.ENTITY_ACTIVE);
            if (isExist) {
                throw new BusinessException("bidding_package_has_evaluation_form");
            }
        }
        evaluationForm.setBiddingCode(command.getBiddingCode());
        evaluationForm.setBiddingName(command.getBiddingName());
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
        Page evaluationForms;
        List<EvaluationFormDto> dto;
        SimpleDateFormat formatter = new SimpleDateFormat("yyyy-MM-dd");
        Date start;
        Date end;
        if(StringUtils.isEmpty(letter)){
            letter = null;
        }

        try {
            start = new SimpleDateFormat("yyyy-MM-dd").parse("1980-12-12");
            if(criteria != null && criteria.getStart() != null){
                start = new SimpleDateFormat("yyyy-MM-dd").parse(formatter.format(criteria.getStart()));
            }
            end = new SimpleDateFormat("yyyy-MM-dd").parse("4000-12-12");
            if (criteria != null && criteria.getEnd() != null){
                end = new SimpleDateFormat("yyyy-MM-dd").parse(formatter.format(criteria.getEnd()));
            }
        } catch (java.text.ParseException ex) {
            throw new BusinessException(ex.getMessage());
        }

        List<EvaluationForm> list = repository.findAll();
        Set<String> states = new HashSet<>();
        Set<String> createBys = new HashSet<>();
        Set<String> biddingCodes = new HashSet<>();

        for (int i = 0; i < list.size(); i++) {
            states.add(list.get(i).getState());
            createBys.add(list.get(i).getCreateBy());
            biddingCodes.add(list.get(i).getBiddingName());
        }


        if(criteria == null){
            evaluationForms = repository.filter(
                    letter, start, end
                    , states, createBys, biddingCodes
                    , pageable);
            dto = MapperUtils.map(evaluationForms.getContent(), EvaluationFormDto.class);
            return new PageImpl(dto, pageable, evaluationForms.getTotalElements());
        }

        if (criteria.getState() == null || criteria.getState().size() == 0) {
            criteria.setState(states);
        }
        if (criteria.getCreateBy() == null || criteria.getCreateBy().size() == 0) {
            criteria.setCreateBy(createBys);
        }
        if (criteria.getBiddingName() == null || criteria.getBiddingName().size() == 0) {
            criteria.setBiddingName(biddingCodes);
        }
       evaluationForms = repository.filter(
                letter, start, end,
                criteria.getBiddingName(), criteria.getCreateBy(), criteria.getState(), pageable);
        dto = MapperUtils.map(evaluationForms.getContent(), EvaluationFormDto.class);
        return new PageImpl(dto, pageable, evaluationForms.getTotalElements());
    }

    public EvaluationForm getOneEvaluationForm(Long cid, String uid, String id) {
        Optional<EvaluationForm> biddingDocumentOptional = repository.findById(id);

        if (biddingDocumentOptional.isEmpty()) {
            throw new BsrException(400, "evaluation_form_not_found");
        }
        return biddingDocumentOptional.get();
    }

    @Transactional
    public EvaluationFormDto changeState(Long companyId, String actorId, String id, String nextState){
        Optional<EvaluationForm> evaluationFormOptional = repository.findByCompanyIdAndIdAndStatus
                (companyId, id, Constants.ENTITY_ACTIVE);
        if (evaluationFormOptional.isEmpty()) {
            throw new BusinessException("evaluation_form_not_found");
        }
        EvaluationForm evaluationForm = evaluationFormOptional.get();
        evaluationForm.setState(nextState);
        evaluationForm.setUpdateBy(actorId);
        evaluationForm.setModifiedDate(Date.from(Instant.now()));
        return MapperUtils.map(repository.save(evaluationForm), EvaluationFormDto.class);
    }
}
