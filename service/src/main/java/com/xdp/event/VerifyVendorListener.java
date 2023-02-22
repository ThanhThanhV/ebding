package com.xdp.event;

import com.xdp.dto.PurchaseRequisitionCreateDto;
import com.xdp.event.common.InternalEventListener;
import com.xdp.lib.utils.Loggable;
import com.xdp.service.PurchaseRequisitionItemService;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.context.annotation.Lazy;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

@Component
@Log4j2
public class VerifyVendorListener implements Loggable {
//    private final PurchaseRequisitionItemService purchaseRequisitionItemService;

//    @Async
    @EventListener
    public void verifyVendorEventListener(VerifyVendorEvent event) throws InterruptedException {
        getLogger().info("Processing event: '{}'", event.toString());
    }
}
