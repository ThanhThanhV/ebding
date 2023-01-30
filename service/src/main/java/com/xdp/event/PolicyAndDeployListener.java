package com.xdp.event;

import com.xdp.dto.PurchaseRequisitionCreateDto;
import com.xdp.event.common.InternalEventListener;
import com.xdp.lib.utils.Loggable;
import com.xdp.service.DocumentService;
import com.xdp.service.PurchaseRequisitionItemService;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Lazy;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Component
@Lazy(value = false)
@RequiredArgsConstructor
public class PolicyAndDeployListener implements InternalEventListener<PolicyAnDeployEvent>, Loggable {
    private final DocumentService documentService;

    @Override
    @EventListener
    public void onEvent(PolicyAnDeployEvent event) {
        getLogger().info("Processing event notice: '{}'", event.toString());

    }
}
