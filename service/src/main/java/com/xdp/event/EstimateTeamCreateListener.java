package com.xdp.event;

import com.xdp.dto.EstimateTeamDto;
import com.xdp.event.common.InternalEventListener;

import com.xdp.service.BiddingPackageLetterService;
import com.xdp.service.PurchaseRequisitionService;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Lazy;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Component
@Lazy(value = false)
@RequiredArgsConstructor
public class EstimateTeamCreateListener  implements InternalEventListener<EstimateTeamCreateEvent> {
    private static final Logger LOGGER = LoggerFactory.getLogger(EstimateTeamCreateListener.class);
    private final PurchaseRequisitionService purchaseRequisitionService;

    @Override
    @EventListener
    public void onEvent(EstimateTeamCreateEvent event) {
        LOGGER.info("Processing event: '{}'", event.toString());
        EstimateTeamDto data = event.getData();
        purchaseRequisitionService.updateCostEstimateProcessV2(event.getCompanyId(), data.getCurrentState(), data.getPrNumbers());
    }
}
