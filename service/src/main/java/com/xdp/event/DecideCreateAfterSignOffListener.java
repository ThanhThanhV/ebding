package com.xdp.event;

import com.esotericsoftware.minlog.Log;
import com.xdp.dto.DecideCreateDto;
import com.xdp.dto.EaCreateDto;
import com.xdp.event.common.InternalEventListener;
import com.xdp.extern.DecideService;

import com.xdp.lib.utils.StaticContextAccessor;
import com.xdp.service.BiddingPackageLetterService;
import com.xdp.service.BiddingPackageService;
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
public class DecideCreateAfterSignOffListener implements InternalEventListener<DecideCreateAfterSignOffEvent> {
    private static final Logger LOGGER = LoggerFactory.getLogger(DecideCreateAfterSignOffListener.class);
    @Override
    @EventListener
    public void onEvent(DecideCreateAfterSignOffEvent event) {
        LOGGER.info("Processing event: '{}'", event.toString());
        try {
            DecideCreateDto data = event.getData();
            StaticContextAccessor.getBean(DecideService.class).postCreateDecideAfterSignOff(event.getCompanyId(), data);
        } catch (Exception ex) {
            Log.error(ex.getMessage());
        }
    }
}
