package com.xdp.event;

import com.xdp.dto.BidsOpenReportCreateUpdateDto;
import com.xdp.event.common.InternalEventListener;

import com.xdp.service.BidsBaseInfoService;
import com.xdp.service.BidsOpenReportService;
import com.xdp.service.BidsVendorService;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Lazy;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Component
@Lazy(value = false)
@RequiredArgsConstructor
public class BidsOpenReportCreateUpdateListener implements InternalEventListener<BidsOpenReportCreateUpdateEvent> {
    private static final Logger LOGGER = LoggerFactory.getLogger(BidsOpenReportCreateUpdateListener.class);
    private final BidsVendorService bidsVendorService;
    private final BidsBaseInfoService bidsBaseInfoService;

    @Override
    @EventListener
    public void onEvent(BidsOpenReportCreateUpdateEvent event) {
        LOGGER.info("Processing event: '{}'", event.toString());
        BidsOpenReportCreateUpdateDto data = event.getData();
//        create bids vendor
        bidsVendorService.create(event.getCompanyId(), data.getActorId(), data.getBidsOpenReportId(),
                data.getBidsVendorCreateCommands());
//        create or update bids base info
        bidsBaseInfoService.createOrUpdate(event.getCompanyId(), data.getActorId(), data.getBidsOpenReportId()+"",
                data.getBidsBaseInfoCreateUpdateCommands());
    }
}
