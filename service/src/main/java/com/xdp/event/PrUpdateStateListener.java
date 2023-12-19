package com.xdp.event;

import com.xdp.dto.BpCreateOrUpdateDto;
import com.xdp.event.common.InternalEventListener;
import com.xdp.lib.utils.Loggable;
import com.xdp.service.PurchaseRequisitionService;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Lazy;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.Set;
import java.util.stream.Collectors;

@Component
@Lazy(value = false)
@RequiredArgsConstructor
public class PrUpdateStateListener implements InternalEventListener<BpCreateOrUpdateEvent>, Loggable {
    private final PurchaseRequisitionService purchaseRequisitionService;

    @Override
    @EventListener
    public void onEvent(BpCreateOrUpdateEvent event) {
        BpCreateOrUpdateDto dto = event.getData();
//        purchaseRequisitionService.updateStateAfterCreateUpdateBp(event.getCompanyId(), dto.getChangedPrNumbers());
    }
}
