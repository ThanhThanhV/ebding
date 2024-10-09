package com.xdp.event;

import com.xdp.dto.VendorRfqUpdateDto;
import com.xdp.event.common.InternalEventListener;

import com.xdp.service.BiddingPackageLetterService;
import com.xdp.service.RequestForQuotationItemService;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Lazy;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Component
@Lazy(value = false)
@RequiredArgsConstructor
public class VendorRfqUpdateListener implements InternalEventListener<VendorRfqUpdateEvent> {
    private static final Logger LOGGER = LoggerFactory.getLogger(VendorRfqUpdateListener.class);
    private final RequestForQuotationItemService requestForQuotationItemService;

    @Override
    @EventListener
    public void onEvent(VendorRfqUpdateEvent event) {
        LOGGER.info("Processing event: '{}'", event.toString());
        VendorRfqUpdateDto data = event.getData();
        requestForQuotationItemService.updateQuotation(event.getCompanyId(), data.getActor(), data.getRfqNumber(),
                data.getPrNumber(), data.getItemUpdateCommandList());
    }
}
