package com.xdp.event;

import com.xdp.dto.BpDeleteDto;
import com.xdp.event.common.InternalEventListener;
import com.xdp.lib.utils.Loggable;
import com.xdp.service.PolicyAndDeployService;
import com.xdp.service.PurchaseRequisitionService;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Lazy;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;
import java.util.stream.Collectors;

@Component
@Lazy(value = false)
@RequiredArgsConstructor
public class BpDeleteListener implements InternalEventListener<BpDeleteEvent>, Loggable {
    private final PurchaseRequisitionService purchaseRequisitionService;
    private final PolicyAndDeployService policyAndDeployService;

    @Override
    @EventListener
    public void onEvent(BpDeleteEvent event) {
        BpDeleteDto data = event.getData();
        Set<String> prNumbers = Arrays.stream(data.getPrNumbers().split(",")).collect(Collectors.toSet());
        purchaseRequisitionService.updateStateAfterCreateUpdateBp(event.getCompanyId(), prNumbers, new HashSet<>());
        policyAndDeployService.deleteIfBiddingDelete(data.getBiddingPackageCode());
    }
}
