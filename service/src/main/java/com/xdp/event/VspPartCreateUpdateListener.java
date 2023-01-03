package com.xdp.event;

import com.xdp.dto.VspPartCreateDto;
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
public class VspPartCreateUpdateListener implements InternalEventListener<VspPartCreateUpdateEvent>, Loggable {
    private final BiddingPackageItemService biddingPackageItemService;

    @Override
    @EventListener
    public void onEvent(VspPartCreateUpdateEvent event) {
        VspPartCreateDto data = event.getData();
        biddingPackageItemService.updateInfoByVendorSelectionPlan
                (event.getCompanyId(), data.getActor(), data.getVendorSelectionPlanId(), data.getPartCode(),
                        data.getBiddingPackageCode(), data.getItems());
    }
}
