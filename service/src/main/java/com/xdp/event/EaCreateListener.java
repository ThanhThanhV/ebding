package com.xdp.event;

import com.xdp.dto.EaCreateDto;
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
public class EaCreateListener implements InternalEventListener<EaCreateEvent> {
    private static final Logger LOGGER = LoggerFactory.getLogger(EaCreateListener.class);
    private final PurchaseRequisitionService purchaseRequisitionService;

    @Override
    @EventListener
    public void onEvent(EaCreateEvent event) {
        LOGGER.info("Processing event: '{}'", event.toString());
        EaCreateDto data = event.getData();
        purchaseRequisitionService.updateProcessByEstimateAppraisal
                (event.getCompanyId(), data.getCurrentState(), data.getPrNumber());
    }
}
