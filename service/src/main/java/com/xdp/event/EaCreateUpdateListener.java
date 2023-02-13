package com.xdp.event;

import com.xdp.dto.EaCreateUpdateDto;
import com.xdp.event.common.InternalEventListener;
import com.xdp.lib.utils.Loggable;
import com.xdp.service.EstimateAppraisalDecisionService;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Lazy;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Component
@Lazy(value = false)
@RequiredArgsConstructor
public class EaCreateUpdateListener implements InternalEventListener<EaCreateUpdateEvent>, Loggable {
    private final EstimateAppraisalDecisionService estimateAppraisalDecisionService;

    @Override
    @EventListener
    public void onEvent(EaCreateUpdateEvent event) {
        getLogger().info("Processing event: '{}'", event.toString());
        EaCreateUpdateDto data = event.getData();
        estimateAppraisalDecisionService.create(event.getCompanyId(), data.getActorId(), data.getEstimateAppraisalId(),
                data.getDecisionCreateCommandList());
    }
}
