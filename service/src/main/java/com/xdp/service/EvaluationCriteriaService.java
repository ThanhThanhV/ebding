package com.xdp.service;

import com.xdp.dto.EvaluationCriteriaDto;
import com.xdp.lib.utils.MapperUtils;
import com.xdp.repository.EvaluationCriteriaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class EvaluationCriteriaService {
    private final EvaluationCriteriaRepository evaluationCriteriaRepository;

    @Transactional(readOnly = true)
    public Page<EvaluationCriteriaDto> filterByEvaluationType(Long companyId, String evaluationTypeId, Pageable pageable){
        Page evaluationCriteria = evaluationCriteriaRepository.filter(companyId, evaluationTypeId, pageable);
        List<EvaluationCriteriaDto> dto = MapperUtils.map(evaluationCriteria.getContent(), EvaluationCriteriaDto.class);
        return new PageImpl<>(dto, pageable, evaluationCriteria.getTotalElements());
    }
}
