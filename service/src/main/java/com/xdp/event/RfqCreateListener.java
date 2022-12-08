package com.xdp.event;

import com.xdp.dto.RequestForQuotationCreateDto;
import com.xdp.event.common.InternalEventListener;
import com.xdp.lib.utils.Loggable;
import com.xdp.service.RequestForQuotationItemService;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

@Component
@Lazy(value = false)
@RequiredArgsConstructor
public class RfqCreateListener implements InternalEventListener<RfqCreateEvent>, Loggable {
    private final RequestForQuotationItemService requestForQuotationItemService;

    @Override
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void onEvent(RfqCreateEvent event) {
        getLogger().info("Processing event: '{}'", event.toString());
        RequestForQuotationCreateDto data = event.getData();
        requestForQuotationItemService.create(event.getCompanyId(), data.getActor(), data.getItems());
    }
}
