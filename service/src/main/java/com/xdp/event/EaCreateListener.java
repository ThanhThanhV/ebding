package com.xdp.event;

import com.xdp.dto.EaCreateDto;
import com.xdp.event.common.InternalEventListener;
import com.xdp.lib.utils.Loggable;
import com.xdp.service.PurchaseRequisitionService;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Lazy;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Component
@Lazy(value = false)
@RequiredArgsConstructor
public class EaCreateListener implements InternalEventListener<EaCreateEvent>, Loggable {
    private final PurchaseRequisitionService purchaseRequisitionService;

    @Override
    @EventListener
    public void onEvent(EaCreateEvent event) {
        getLogger().info("Processing event: '{}'", event.toString());
        EaCreateDto data = event.getData();
        purchaseRequisitionService.updateProcessByEstimateAppraisal
                (event.getCompanyId(), data.getCurrentState(), data.getPrNumber());
    }
}
