package com.xdp.service;

import com.xdp.command.EvaluationTypeCreateCommand;
import com.xdp.command.EvaluationTypeUpdateCommand;
import com.xdp.dto.EvaluationTypeCreateDto;
import com.xdp.dto.EvaluationTypeDto;
import com.xdp.dto.EvaluationTypeUpdateDto;
import com.xdp.event.EvaluationTypeCreateEvent;
import com.xdp.event.EvaluationTypeUpdateEvent;
import com.xdp.lib.exceptions.BusinessException;
import com.xdp.lib.utils.Loggable;
import com.xdp.lib.utils.MapperUtils;
import com.xdp.model.EvaluationType;
import com.xdp.repository.EvaluationCriteriaRepository;
import com.xdp.repository.EvaluationTypeRepository;
import com.xdp.utils.constant.Constants;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class EvaluationTypeService implements Loggable {
    private final EvaluationTypeRepository evaluationTypeRepository;

    private final EvaluationCriteriaRepository evaluationCriteriaRepository;
    private final ApplicationEventPublisher applicationEventPublisher;

    @Transactional(readOnly = true)
    public EvaluationTypeDto findOne(Long companyId, String evaluationFormId, String evaluationId) {
        Optional<EvaluationType> evaluationTypeOptional = evaluationTypeRepository.findByCompanyIdAndEvaluationFormIdAndEvaluationIdAndStatus
                (companyId, evaluationFormId, evaluationId, Constants.ENTITY_ACTIVE);
        if (evaluationTypeOptional.isEmpty()) {
            throw new BusinessException("evaluation_type_not_found");
        }
        return MapperUtils.map(evaluationTypeOptional.get(), EvaluationTypeDto.class);
    }

    @Transactional
    public EvaluationTypeDto createOrUpdate(Long companyId, String actorId, EvaluationTypeCreateCommand command) {
        Optional<EvaluationType> optional =
                evaluationTypeRepository.findByCompanyIdAndEvaluationFormIdAndEvaluationIdAndStatus
                        (companyId, command.getEvaluationFormId(), command.getEvaluationId(), Constants.ENTITY_ACTIVE);
        if (optional.isEmpty()) {
            EvaluationType builder = EvaluationType.builder()
                    .companyId(companyId)
                    .evaluationFormId(command.getEvaluationFormId())
                    .isForBidding(command.isForBidding())
                    .evaluationMethod(command.getEvaluationMethod())
                    .score(command.getScore())
                    .minScore(command.getMinScore())
                    .percentageScorePrice(command.getPercentageScorePrice())
                    .percentageScoreTech(command.getPercentageScoreTech())
                    .evaluationId(command.getEvaluationId())
                    .createBy(actorId)
                    .build();
            EvaluationType evaluationType = evaluationTypeRepository.save(builder);

//        publish event to create evaluation criteria
            EvaluationTypeCreateDto data = EvaluationTypeCreateDto.builder()
                    .actorId(actorId)
                    .evaluationTypeId(evaluationType.getId())
                    .createCommands(command.getCriteriaList())
                    .build();
            applicationEventPublisher.publishEvent(new EvaluationTypeCreateEvent(companyId, data));

            return MapperUtils.map(evaluationType, EvaluationTypeDto.class);
        }
        else {
            return update(companyId,actorId, command.getEvaluationId(), command, optional.get());
        }
    }

    @Transactional
    public EvaluationTypeDto update(Long companyId, String actorId, String evaluationId, EvaluationTypeCreateCommand command, EvaluationType evaluationType) {

        evaluationType.setEvaluationId(command.getEvaluationId());
        evaluationType.setForBidding(command.isForBidding());
        evaluationType.setEvaluationMethod(command.getEvaluationMethod());
        evaluationType.setScore(command.getScore());
        evaluationType.setMinScore(command.getMinScore());
        evaluationType.setPercentageScoreTech(command.getPercentageScoreTech());
        evaluationType.setPercentageScorePrice(command.getPercentageScorePrice());

        evaluationTypeRepository.save(evaluationType);

//        evaluationCriteriaRepository.deleteByCompanyIdAndEvaluationTypeIdAndEvaluationId(companyId, evaluationType.getId(), evaluationId);

//        publish event to create evaluation criteria
        EvaluationTypeCreateDto data = EvaluationTypeCreateDto.builder()
                .actorId(actorId)
                .evaluationTypeId(evaluationType.getId())
                .createCommands(command.getCriteriaList())
                .build();
        applicationEventPublisher.publishEvent(new EvaluationTypeCreateEvent(companyId, data));

        return MapperUtils.map(evaluationType, EvaluationTypeDto.class);
    }
}
