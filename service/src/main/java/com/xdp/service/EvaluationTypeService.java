package com.xdp.service;

import com.xdp.dto.EvaluationTypeDto;
import com.xdp.lib.exceptions.BusinessException;
import com.xdp.lib.utils.Loggable;
import com.xdp.lib.utils.MapperUtils;
import com.xdp.model.EvaluationType;
import com.xdp.repository.EvaluationTypeRepository;
import com.xdp.utils.constant.Constants;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class EvaluationTypeService implements Loggable {
    private final EvaluationTypeRepository evaluationTypeRepository;

    @Transactional(readOnly = true)
    public EvaluationTypeDto findOne(Long companyId, String evaluationFormId, String type){
        Optional<EvaluationType> evaluationTypeOptional = evaluationTypeRepository.findByCompanyIdAndEvaluationFormIdAndTypeAndStatus
                (companyId, evaluationFormId, type, Constants.ENTITY_ACTIVE);
        if(evaluationTypeOptional.isEmpty()){
            throw new BusinessException("evaluation_type_not_found");
        }
        return MapperUtils.map(evaluationTypeOptional.get(), EvaluationTypeDto.class);
    }
}
