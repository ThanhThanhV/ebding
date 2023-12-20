package com.xdp.service;

import com.xdp.command.*;
import com.xdp.dto.EvaluationFormDto;
import com.xdp.dto.PermissionResultDto;
import com.xdp.event.AsyncChangeStateEvent;
import com.xdp.event.AsyncCompleteCheckListEvent;
import com.xdp.lib.exceptions.BusinessException;
import com.xdp.lib.service.BaseService;
import com.xdp.lib.utils.Loggable;
import com.xdp.lib.utils.MapperUtils;
import com.xdp.model.EvaluationForm;
import com.xdp.model.EvaluationType;
import com.xdp.model.PolicyAndDeploy;
import com.xdp.repository.EvaluationFormRepository;
import com.xdp.utils.constant.Constants;
import com.xdp.utils.constant.ValidationCode;
import com.xdp.utils.enums.CheckListTypeEnum;
import com.xdp.utils.enums.EvaluationFormStateEnum;
import com.xdp.utils.enums.ObjectAssignStateEnum;
import org.apache.commons.lang.StringUtils;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.sql.Timestamp;
import java.text.SimpleDateFormat;
import java.time.Instant;
import java.util.*;

@Service
public class EvaluationFormService extends BaseService<EvaluationForm, String, EvaluationFormRepository> implements Loggable {
    private final StateService stateService;
    private final EvaluationTypeService evaluationTypeService;
    private final PermissionService permissionService;
    private final ApplicationEventPublisher applicationEventPublisher;

    public EvaluationFormService(EvaluationFormRepository repository, StateService stateService,
                                 EvaluationTypeService evaluationTypeService, PermissionService permissionService, ApplicationEventPublisher applicationEventPublisher) {
        super(repository);
        this.stateService = stateService;
        this.evaluationTypeService = evaluationTypeService;
        this.permissionService = permissionService;
        this.applicationEventPublisher = applicationEventPublisher;
    }

    @Transactional
    public EvaluationFormDto create(Long companyId, String actorId, EvaluationFormCreateCommand evaluationFormCreateCommand) {
        boolean isExist = repository.existsByCompanyIdAndBiddingCodeAndStatusAndStateNot
                (companyId, evaluationFormCreateCommand.getBiddingCode(), Constants.ENTITY_ACTIVE,
                        EvaluationFormStateEnum.CANCELED.getValue());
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
                .biddingForm(evaluationFormCreateCommand.getBiddingForm())
                .createBy(actorId)
                .updateBy(actorId)
                .build();

        CheckListCompleteCommand completeCheckListDto = CheckListCompleteCommand.builder()
                .type(CheckListTypeEnum.CHECK_LIST_TYPE_50.getValue())
                .refType(PolicyAndDeploy.class.getSimpleName())
                .refId(evaluationForm.getBiddingCode())
                .state(ObjectAssignStateEnum.IN_PROGRESS.getValue())
                .userId(evaluationForm.getCreateBy())
                .hardComplete(Constants.FORCE_UPDATE)
                .build();
        applicationEventPublisher.publishEvent(new AsyncCompleteCheckListEvent(this, companyId, 0, null, completeCheckListDto));

        CheckListCompleteCommand completeCheckListDto1 = CheckListCompleteCommand.builder()
                .type(CheckListTypeEnum.CHECK_LIST_TYPE_90.getValue())
                .refType(EvaluationForm.class.getSimpleName())
                .refId(evaluationForm.getBiddingCode())
                .state(ObjectAssignStateEnum.COMPLETED.getValue())
                .userId(evaluationForm.getCreateBy())
                .hardComplete(com.xdp.utils.constant.Constants.FORCE_UPDATE)
                .build();
        applicationEventPublisher.publishEvent(new AsyncCompleteCheckListEvent(this, companyId, 0, null, completeCheckListDto1));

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
        if (!validState.contains(evaluationForm.getState())) {
            throw new BusinessException("evaluation_form_state_invalid");
        }
        if (!evaluationForm.getBiddingCode().equals(command.getBiddingCode())) {
            boolean isExist = repository.existsByCompanyIdAndBiddingCodeAndStatusAndStateNot
                    (companyId, command.getBiddingCode(), Constants.ENTITY_ACTIVE,
                            EvaluationFormStateEnum.CANCELED.getValue());
            if (isExist) {
                throw new BusinessException("bidding_package_has_evaluation_form");
            }
        }
        evaluationForm.setBiddingCode(command.getBiddingCode());
        evaluationForm.setBiddingName(command.getBiddingName());
        evaluationForm.setBiddingMethod(command.getBiddingMethod());
        evaluationForm.setBiddingForm(command.getBiddingForm());
        evaluationForm.setName(command.getName());
        evaluationForm.setUpdateBy(actorId);
        evaluationForm.setCreateBy(actorId);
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
        SimpleDateFormat formatter = new SimpleDateFormat(Constants.PATTERN_FORMAT_DATE);
        Date start;
        Date end;
        if (StringUtils.isEmpty(letter)) {
            letter = null;
        }
        try {
            start = new SimpleDateFormat(Constants.PATTERN_FORMAT_DATE).parse("1980-12-12T00:00:00");
            if (criteria != null && criteria.getStart() != null) {
                start = new SimpleDateFormat(Constants.PATTERN_FORMAT_DATE).parse(formatter.format(criteria.getStart()));
            }
            end = new SimpleDateFormat(Constants.PATTERN_FORMAT_DATE).parse("4000-12-12T00:00:00");
            if (criteria != null && criteria.getEnd() != null) {
                Calendar c = Calendar.getInstance();
                c.setTime(criteria.getEnd());
                c.add(Calendar.DATE, 1);
                criteria.setEnd(c.getTime());
                end = new SimpleDateFormat(Constants.PATTERN_FORMAT_DATE).parse(formatter.format(criteria.getEnd()));
            }
        } catch (java.text.ParseException ex) {
            throw new BusinessException(ex.getMessage());
        }

        PermissionResultDto perm = permissionService.checkPermission(cid, uid, EvaluationForm.class.getSimpleName());

        if (criteria == null) {
            evaluationForms = repository.filter(
                    cid, letter, start, end,
                    null, null, null,
                    perm.getFull(), perm.getAllowItems(), perm.getGroups(), perm.getFollow(), perm.getOrg(),
                    pageable);

            dto = MapperUtils.map(evaluationForms.getContent(), EvaluationFormDto.class);

            return new PageImpl(dto, pageable, evaluationForms.getTotalElements());
        }
        if (criteria.getState() == null || criteria.getState().size() == 0) {
            criteria.setState(null);
        }
        if (criteria.getCreateBy() == null || criteria.getCreateBy().size() == 0) {
            criteria.setCreateBy(null);
        }
        if (criteria.getBiddingCode() == null || criteria.getBiddingCode().size() == 0) {
            criteria.setBiddingCode(null);
        }

        evaluationForms = repository.filter(
                cid, letter, start, end, criteria.getBiddingCode(), criteria.getCreateBy(), criteria.getState(),
                perm.getFull(), perm.getAllowItems(), perm.getGroups(), perm.getFollow(), perm.getOrg(),
                pageable);

        dto = MapperUtils.map(evaluationForms.getContent(), EvaluationFormDto.class);

        return new PageImpl(dto, pageable, evaluationForms.getTotalElements());
    }

    public EvaluationForm getOneEvaluationForm(Long cid, String uid, String id) {
        Optional<EvaluationForm> biddingDocumentOptional = repository.findById(id);

        if (biddingDocumentOptional.isEmpty()) {
            throw new BusinessException(ValidationCode.evaluation_form_not_found);
        }
        return biddingDocumentOptional.get();
    }

    //@Transactional(readOnly = true)
    public EvaluationFormDto findByBiddingPackage(Long companyId, String biddingPackageCode) {
        Optional<EvaluationForm> evaluationFormOptional = repository.findByCompanyIdAndBiddingCodeAndStatus
                (companyId, biddingPackageCode, Constants.ENTITY_ACTIVE);
        if (evaluationFormOptional.isEmpty()) {
            return new EvaluationFormDto();
        }
        EvaluationFormDto dto = MapperUtils.map(evaluationFormOptional.get(), EvaluationFormDto.class);
        List<EvaluationType> evaluationTypes = evaluationTypeService.findByEvaluationForm(companyId, dto.getId());
        dto.setEvaluationTypes(evaluationTypes);
        return dto;
    }

    //@Transactional(readOnly = true)
    public EvaluationFormDto findGeneralInfo(Long companyId, String actorId, String id) {
        Optional<EvaluationForm> evaluationFormOptional = repository.findByCompanyIdAndIdAndStatus
                (companyId, id, Constants.ENTITY_ACTIVE);
        if (evaluationFormOptional.isEmpty()) {
            return new EvaluationFormDto();
        }
        EvaluationFormDto dto = MapperUtils.map(evaluationFormOptional.get(), EvaluationFormDto.class);
        List<EvaluationType> evaluationTypes = evaluationTypeService.findAllByEvaluationForm(companyId, dto.getId());
        dto.setEvaluationTypes(evaluationTypes);
        return dto;
    }

    //@Transactional(readOnly = true)
    public EvaluationFormDto findGeneralInfoByCode(Long companyId, String actorId, String biddingCode) {
        Optional<EvaluationForm> evaluationFormOptional = repository.findByCompanyIdAndBiddingCodeAndStatus
                (companyId, biddingCode, Constants.ENTITY_ACTIVE);
        if (evaluationFormOptional.isEmpty()) {
            return new EvaluationFormDto();
        }
        EvaluationFormDto dto = MapperUtils.map(evaluationFormOptional.get(), EvaluationFormDto.class);
        List<EvaluationType> evaluationTypes = evaluationTypeService.findAllByEvaluationForm(companyId, dto.getId());
        dto.setEvaluationTypes(evaluationTypes);
        return dto;
    }

    @Transactional
    public EvaluationFormDto changeState(Long companyId, String actorId, String biddingCode, String nextState) {
        Optional<EvaluationForm> evaluationFormOptional = repository.findByCompanyIdAndBiddingCodeAndStatus
                (companyId, biddingCode, Constants.ENTITY_ACTIVE);
        if (evaluationFormOptional.isEmpty()) {
            throw new BusinessException("evaluation_form_not_found");
        }
        EvaluationForm evaluationForm = evaluationFormOptional.get();
        if (StringUtils.isEmpty(nextState)) {
            return MapperUtils.map(evaluationForm, EvaluationFormDto.class);
        }
        evaluationForm.setState(nextState);
        evaluationForm.setUpdateBy(actorId);
        //evaluationForm.setCreateBy(actorId);
        evaluationForm.setModifiedDate(Date.from(Instant.now()));

        if (EvaluationFormStateEnum.CONFIRMED.getValue().equals(nextState)) {
            evaluationTypeService.fillDataFromApprovingForm(companyId, evaluationForm.getId());
        }

        HashMap<String, Object> changeCmd = new HashMap<>() {{
            put("refType", EvaluationForm.class.getSimpleName());
            put("refId", evaluationForm.getId());
            put("state", nextState);
            put("executedPerson", evaluationForm.getCreateBy());
            put("executedAt", new Timestamp((new Date()).getTime()));
        }};
        applicationEventPublisher.publishEvent(new AsyncChangeStateEvent(this, companyId, 0, "AsyncChangeStateEvent", changeCmd));

        return MapperUtils.map(repository.save(evaluationForm), EvaluationFormDto.class);
    }

    public Object changeBuyer(Long companyId, String code, EmployeesCommand employee) {
        List<EvaluationForm> evaluationForms = repository.findByCompanyIdAndBiddingCode(companyId, code);

        if (evaluationForms.isEmpty()) return null;

        evaluationForms.forEach(evaluationForm -> {
            evaluationForm.setCreateBy(employee.getUserId());
        });

        return repository.saveAll(evaluationForms);
    }
}
