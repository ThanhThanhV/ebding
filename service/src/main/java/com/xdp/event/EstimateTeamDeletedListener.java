package com.xdp.event;

import com.xdp.event.common.InternalEventListener;
import com.xdp.lib.utils.Loggable;
import com.xdp.service.PurchaseRequisitionService;
import com.xdp.utils.constant.Constants;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Lazy;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

import java.util.Set;

@Component
@Lazy(value = false)
@RequiredArgsConstructor
public class EstimateTeamDeletedListener implements InternalEventListener<EstimateTeamDeletedEvent>, Loggable {
    private final PurchaseRequisitionService purchaseRequisitionService;

    @Override
    @EventListener
    public void onEvent(EstimateTeamDeletedEvent event) {
        getLogger().info("Processing event: '{}'", event.toString());
        Set<String> prNumbers = event.getData().getPrNumbers();
//        TODO refactor code
        for(String prNumber : prNumbers){
            purchaseRequisitionService.updateCostEstimateProcess(event.getCompanyId(), Constants.REMOVED_ESTIMATE_TEAM, prNumber);
        }
    }
}
