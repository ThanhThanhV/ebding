package com.xdp.event;

import com.xdp.dto.*;
import com.xdp.event.common.InternalEventListener;
import com.xdp.service.BpPartService;
import com.xdp.service.CostEstimatingService;
import com.xdp.service.PurchaseRequisitionService;
import com.xdp.service.TenderNoticeService;
import com.xdp.utils.enums.BiddingPackageEnum;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Lazy;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Component
@Lazy(value = false)
@RequiredArgsConstructor
public class CostEstimatingCreateOrUpdateFromBpListener implements InternalEventListener<CostEstimatingCreateOrUpdateFromBpEvent> {
    private static final Logger LOGGER = LoggerFactory.getLogger(CostEstimatingCreateOrUpdateFromBpListener.class);
    private final CostEstimatingService costEstimatingService;
    @Override
    @EventListener
    public void onEvent(CostEstimatingCreateOrUpdateFromBpEvent event) {
        LOGGER.info("Processing event: '{}'", event.toString());
        CostEstimatingDto data = event.getData();
        if(data.getType() == 1) {
            costEstimatingService.createFromBp(event.getCompanyId(), data.getActor(), data);
        } else if(data.getType() == 2) {
            costEstimatingService.updateFromBp(event.getCompanyId(), data.getActor(), data.getBpId(), data);
        }
    }
}
