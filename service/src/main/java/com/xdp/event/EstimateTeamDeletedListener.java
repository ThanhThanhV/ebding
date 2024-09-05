package com.xdp.event;

import com.xdp.event.common.InternalEventListener;

import com.xdp.service.BiddingPackageLetterService;
import com.xdp.service.PurchaseRequisitionService;
import com.xdp.utils.constant.Constants;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Lazy;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

import java.util.Set;

@Component
@Lazy(value = false)
@RequiredArgsConstructor
public class EstimateTeamDeletedListener implements InternalEventListener<EstimateTeamDeletedEvent> {
    private static final Logger LOGGER = LoggerFactory.getLogger(EstimateTeamDeletedListener.class);
    private final PurchaseRequisitionService purchaseRequisitionService;

    @Override
    @EventListener
    public void onEvent(EstimateTeamDeletedEvent event) {
        LOGGER.info("Processing event: '{}'", event.toString());
        Set<String> prNumbers = event.getData().getPrNumbers();
        purchaseRequisitionService.updateCostEstimateProcessV2(event.getCompanyId(), Constants.REMOVED_ESTIMATE_TEAM, prNumbers);
    }
}
