package com.xdp.event;

import com.xdp.dto.EvaluationTypeCreateUpdateDto;
import com.xdp.event.common.InternalEventListener;

import com.xdp.service.BiddingPackageLetterService;
import com.xdp.service.EvaluationCriteriaService;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Lazy;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Component
@Lazy(value = false)
@RequiredArgsConstructor
public class EvaluationTypeCreateUpdateListener implements InternalEventListener<EvaluationTypeCreateUpdateEvent> {
    private static final Logger LOGGER = LoggerFactory.getLogger(EvaluationTypeCreateUpdateListener.class);
    private final EvaluationCriteriaService evaluationCriteriaService;

    @Override
    @EventListener
    public void onEvent(EvaluationTypeCreateUpdateEvent event) {
        LOGGER.info("Processing event: '{}'", event.toString());
        EvaluationTypeCreateUpdateDto data = event.getData();
        evaluationCriteriaService.create(event.getCompanyId(), data.isForBidding() , data.getActorId(), data.getEvaluationTypeId(),data.getEvaluationId(), data.getCreateCommands());
    }
}
