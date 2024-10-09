package com.xdp.event;

import com.xdp.dto.RequestForQuotationCreateDto;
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
public class RfqCreateListener implements InternalEventListener<RfqCreateEvent> {
    private static final Logger LOGGER = LoggerFactory.getLogger(RfqCreateListener.class);
    private final RequestForQuotationItemService requestForQuotationItemService;

    @Override
    @EventListener
    public void onEvent(RfqCreateEvent event) {
        LOGGER.info("Processing event: '{}'", event.toString());
        RequestForQuotationCreateDto data = event.getData();
        requestForQuotationItemService.create(event.getCompanyId(), data.getActor(), data.getRfqNumber(), data.getItems());
    }
}
