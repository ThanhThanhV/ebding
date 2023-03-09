package com.xdp.event;

import com.xdp.dto.BoRequestReportCreateUpdateDto;
import com.xdp.event.common.InternalEventListener;
import com.xdp.lib.utils.Constants;
import com.xdp.lib.utils.Loggable;
import com.xdp.service.BoRequestReportDecisionService;
import com.xdp.service.BoRequestReportVendorService;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Lazy;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Component
@Lazy(value = false)
@RequiredArgsConstructor
public class BoRequestReportCreateUpdateListener implements InternalEventListener<BoRequestReportCreateUpdateEvent>, Loggable {
    private final BoRequestReportVendorService boRequestReportVendorService;
    private final BoRequestReportDecisionService boRequestReportDecisionService;

    @Override
    @EventListener
    public void onEvent(BoRequestReportCreateUpdateEvent event) {
        getLogger().info("Processing event: '{}'", event.toString());
        BoRequestReportCreateUpdateDto data = event.getData();
        if(Constants.CMD_CREATE.equals(data.getAction())){
            boRequestReportVendorService.create
                    (event.getCompanyId(), data.getActorId(), data.getBidOpenRequestReportId(), data.getVendorCommands());
        }
        boRequestReportDecisionService.createOrUpdate(event.getCompanyId(), data.getActorId(), data.getBidOpenRequestReportId(),
                data.getDecisionCommands());
    }
}
