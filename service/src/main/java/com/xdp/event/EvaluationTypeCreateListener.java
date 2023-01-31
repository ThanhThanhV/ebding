package com.xdp.event;

import com.xdp.dto.EvaluationTypeCreateDto;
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
public class EvaluationTypeCreateListener implements InternalEventListener<EvaluationTypeCreateEvent>, Loggable {
    private final EvaluationCriteriaService evaluationCriteriaService;

    @Override
    @EventListener
    public void onEvent(EvaluationTypeCreateEvent event) {
        getLogger().info("Processing event: '{}'", event.toString());
        EvaluationTypeCreateDto data = event.getData();
        evaluationCriteriaService.create(event.getCompanyId(), data.getActorId(), data.getEvaluationTypeId(), data.getCreateCommands());
    }
}
