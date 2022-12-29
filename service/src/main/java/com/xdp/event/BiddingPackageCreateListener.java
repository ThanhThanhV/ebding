package com.xdp.event;

import com.xdp.dto.BiddingPackageCreateDto;
import com.xdp.event.common.InternalEventListener;
import com.xdp.lib.utils.Loggable;
import com.xdp.service.BiddingPackageItemService;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Lazy;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Component
@Lazy(value = false)
@RequiredArgsConstructor
public class BiddingPackageCreateListener implements InternalEventListener<BiddingPackageCreateEvent>, Loggable {
    private final BiddingPackageItemService biddingPackageItemService;

    @Override
    @EventListener
    public void onEvent(BiddingPackageCreateEvent event) {
        getLogger().info("Processing event: '{}'", event.toString());
        BiddingPackageCreateDto data = event.getData();
        biddingPackageItemService.create(event.getCompanyId(), data.getActor(), data.getBiddingPackageCode(), data.getItems());
    }
}
