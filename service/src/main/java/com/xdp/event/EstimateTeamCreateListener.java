package com.xdp.event;

import com.xdp.dto.EstimateTeamDto;
import com.xdp.event.common.InternalEventListener;
import com.xdp.lib.utils.Loggable;
import com.xdp.service.PurchaseRequisitionService;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Lazy;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Component
@Lazy(value = false)
@RequiredArgsConstructor
public class EstimateTeamCreateListener  implements InternalEventListener<EstimateTeamCreateEvent>, Loggable {
    private final PurchaseRequisitionService purchaseRequisitionService;

    @Override
    @EventListener
    public void onEvent(EstimateTeamCreateEvent event) {
        getLogger().info("Processing event: '{}'", event.toString());
        EstimateTeamDto data = event.getData();
        for(String prNumber : data.getPrNumbers()){
            purchaseRequisitionService.updateCostEstimateProcess(event.getCompanyId(), data.getCurrentState(), prNumber);
        }
    }
}
