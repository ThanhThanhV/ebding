package com.xdp.event;

import com.xdp.dto.EvaluationTypeCreateUpdateDto;
import com.xdp.event.common.InternalEventListener;
import com.xdp.lib.utils.Loggable;
import com.xdp.service.EvaluationCriteriaService;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Lazy;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Component
@Lazy(value = false)
@RequiredArgsConstructor
public class EvaluationTypeCreateUpdateListener implements InternalEventListener<EvaluationTypeCreateUpdateEvent>, Loggable {
    private final EvaluationCriteriaService evaluationCriteriaService;

    @Override
    @EventListener
    public void onEvent(EvaluationTypeCreateUpdateEvent event) {
        getLogger().info("Processing event: '{}'", event.toString());
        EvaluationTypeCreateUpdateDto data = event.getData();
        evaluationCriteriaService.create(event.getCompanyId(), data.isForBidding() , data.getActorId(), data.getEvaluationTypeId(),data.getEvaluationId(), data.getCreateCommands());
    }
}
