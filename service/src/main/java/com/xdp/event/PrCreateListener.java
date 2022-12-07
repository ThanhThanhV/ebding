package com.xdp.event;

import com.xdp.command.PRItemCreateCommand;
import com.xdp.command.PurchaseRequisitionCreateCommand;
import com.xdp.dto.PurchaseRequisitionCreateDto;
import com.xdp.event.common.InternalEventListener;
import com.xdp.lib.utils.Loggable;
import com.xdp.service.PurchaseRequisitionItemService;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

@Component
@Lazy(value = false)
@RequiredArgsConstructor
public class PrCreateListener implements InternalEventListener<PrCreateEvent>, Loggable {
    private final PurchaseRequisitionItemService purchaseRequisitionItemService;

    @Override
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void onEvent(PrCreateEvent event) {
        getLogger().info("Processing event: '{}'", event.toString());
        PurchaseRequisitionCreateDto data = event.getData();
        purchaseRequisitionItemService.create(event.getCompanyId(), data.getActor(), data.getPurchaseRequisitionId(), data.getItems());
    }
}
