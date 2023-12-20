package com.xdp.event;

import com.xdp.dto.BiddingPackageItemDto;
import com.xdp.dto.BpCreateOrUpdateDto;
import com.xdp.event.common.InternalEventListener;
import com.xdp.lib.utils.Loggable;
import com.xdp.service.BiddingPackageItemService;
import com.xdp.service.PurchaseRequisitionService;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Lazy;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Component
@Lazy(value = false)
@RequiredArgsConstructor
public class BpCreateUpdateListener implements InternalEventListener<BpCreateOrUpdateEvent>, Loggable {
    private final BiddingPackageItemService biddingPackageItemService;
    private final PurchaseRequisitionService purchaseRequisitionService;

    @Override
    @EventListener
    public void onEvent(BpCreateOrUpdateEvent event) {
        getLogger().info("Processing event: '{}'", event.toString());
        BpCreateOrUpdateDto data = event.getData();
        List<BiddingPackageItemDto> list = biddingPackageItemService.createOrUpdate(event.getCompanyId(), data.getActor(), data.getBiddingPackageCode(), data.getItems());

        Set<String> itemIds = new HashSet<>();
        for (BiddingPackageItemDto item : list) {
            itemIds.add(item.getPrItemId());
        }
        BpCreateOrUpdateDto dto = event.getData();
        purchaseRequisitionService.updateStateAfterCreateUpdateBp(event.getCompanyId(), dto.getChangedPrNumbers(), itemIds);
    }
}
