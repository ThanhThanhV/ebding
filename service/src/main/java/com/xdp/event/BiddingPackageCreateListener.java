package com.xdp.event;

import com.xdp.dto.BpCreateOrUpdateDto;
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
public class BiddingPackageCreateListener implements InternalEventListener<BpCreateOrUpdateEvent>, Loggable {
    private final BiddingPackageItemService biddingPackageItemService;

    @Override
    @EventListener
    public void onEvent(BpCreateOrUpdateEvent event) {
        getLogger().info("Processing event: '{}'", event.toString());
        BpCreateOrUpdateDto data = event.getData();
        biddingPackageItemService.createOrUpdate(event.getCompanyId(), data.getActor(), data.getBiddingPackageCode(), data.getItems());
    }
}
