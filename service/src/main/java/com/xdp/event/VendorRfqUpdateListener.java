package com.xdp.event;

import com.xdp.dto.VendorRfqUpdateDto;
import com.xdp.event.common.InternalEventListener;
import com.xdp.lib.utils.Loggable;
import com.xdp.service.RequestForQuotationItemService;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionalEventListener;

@Component
@Lazy(value = false)
@RequiredArgsConstructor
public class VendorRfqUpdateListener implements InternalEventListener<VendorRfqUpdateEvent>, Loggable {
    private final RequestForQuotationItemService requestForQuotationItemService;

    @Override
    @TransactionalEventListener
    public void onEvent(VendorRfqUpdateEvent event) {
        getLogger().info("Processing event: '{}'", event.toString());
        VendorRfqUpdateDto data = event.getData();
        requestForQuotationItemService.updateQuotation(event.getCompanyId(), data.getActor(), data.getRfqNumber(),
                data.getPrNumber(), data.getItemUpdateCommandList());
    }
}
