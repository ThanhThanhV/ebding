package com.xdp.service;

import com.xdp.command.EvaluationFormCreateCommand;
import com.xdp.command.EvaluationFormUpdateCommand;
import com.xdp.dto.EvaluationFormDto;
import com.xdp.lib.exceptions.BusinessException;
import com.xdp.lib.utils.Constants;
import com.xdp.lib.utils.Loggable;
import com.xdp.lib.utils.MapperUtils;
import com.xdp.model.EvaluationForm;
import com.xdp.repository.EvaluationFormRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.sql.Date;
import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class EvaluationFormService  implements Loggable {
    private final EvaluationFormRepository evaluationFormRepository;

    @Transactional
    public EvaluationFormDto create(Long companyId, String actorId, EvaluationFormCreateCommand evaluationFormCreateCommand){
        boolean isExist = evaluationFormRepository.existByCompanyIdAndBiddingCodeAndStatus
                (companyId, evaluationFormCreateCommand.getBiddingCode(), Constants.ENTITY_ACTIVE);
        if(isExist){
            throw new BusinessException("bidding_package_has_evaluation_form");
        }
        EvaluationForm evaluationForm = EvaluationForm.builder()
                .code(generateCode())
                .name(evaluationFormCreateCommand.getName())
                .biddingCode(evaluationFormCreateCommand.getBiddingCode())
                .biddingMethod(evaluationFormCreateCommand.getBiddingMethod())
                .biddingType(evaluationFormCreateCommand.getBiddingType())
                .createBy(actorId)
                .build();

        return MapperUtils.map(evaluationFormRepository.save(evaluationForm), EvaluationFormDto.class);
    }

    @Transactional
    public EvaluationFormDto update(Long companyId, String actorId, String id, EvaluationFormUpdateCommand command){
        Optional<EvaluationForm> evaluationFormOptional = evaluationFormRepository.findByCompanyIdAndIdAndStatus
                (companyId, id, Constants.ENTITY_ACTIVE);
        if(evaluationFormOptional.isEmpty()){
            throw new BusinessException("evaluation_form_not_found");
        }
        EvaluationForm evaluationForm = evaluationFormOptional.get();
        if(!evaluationForm.getBiddingCode().equals(command.getBiddingCode())){
            boolean isExist = evaluationFormRepository.existByCompanyIdAndBiddingCodeAndStatus
                    (companyId, command.getBiddingCode(), Constants.ENTITY_ACTIVE);
            if(isExist){
                throw new BusinessException("bidding_package_has_evaluation_form");
            }
        }
        evaluationForm.setBiddingCode(command.getBiddingCode());
        evaluationForm.setBiddingMethod(command.getBiddingMethod());
        evaluationForm.setName(command.getName());
        evaluationForm.setUpdateBy(actorId);
        evaluationForm.setModifiedDate(Date.from(Instant.now()));
        return MapperUtils.map(evaluationFormRepository.save(evaluationForm), EvaluationFormDto.class);
    }

    @Transactional(readOnly = true)
    public EvaluationFormDto findOne(Long companyId, String id){
        Optional<EvaluationForm> evaluationFormOptional = evaluationFormRepository.findByCompanyIdAndIdAndStatus
                (companyId, id, Constants.ENTITY_ACTIVE);
        if(evaluationFormOptional.isEmpty()){
            throw new BusinessException("evaluation_form_not_found");
        }
        return MapperUtils.map(evaluationFormOptional.get(), EvaluationFormDto.class);
    }

    private String generateCode(){
        return "MDG_" + UUID.randomUUID().toString();
    }
}
