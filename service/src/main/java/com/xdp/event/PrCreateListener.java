package com.xdp.event;

import com.xdp.dto.PurchaseRequisitionCreateDto;
import com.xdp.event.common.InternalEventListener;
import com.xdp.lib.utils.Loggable;
import com.xdp.service.PurchaseRequisitionItemService;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Lazy;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Component
@Lazy(value = false)
@RequiredArgsConstructor
public class PrCreateListener implements InternalEventListener<PrCreateEvent>, Loggable {
    private final PurchaseRequisitionItemService purchaseRequisitionItemService;

    @Override
    @EventListener
    public void onEvent(PrCreateEvent event) {
        getLogger().info("Processing event: '{}'", event.toString());
        PurchaseRequisitionCreateDto data = event.getData();
        purchaseRequisitionItemService.createOrUpdate(event.getCompanyId(), data.getActor(),
                data.getPurchaseRequisitionId(), data.getItems(), data.getCurrencyCode(), data.getPrTaxPercent(),
                data.getDivisionRefNo(), data.getPrNumber());
    }
}
