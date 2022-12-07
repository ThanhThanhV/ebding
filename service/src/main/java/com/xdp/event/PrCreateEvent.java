package com.xdp.event;

import com.xdp.command.PurchaseRequisitionCreateCommand;
import com.xdp.dto.PurchaseRequisitionItemDto;
import com.xdp.event.common.GenericInternalEvent;
import lombok.EqualsAndHashCode;
import lombok.ToString;

@ToString(callSuper = true)
@EqualsAndHashCode(callSuper = true)
public class PrCreateEvent extends GenericInternalEvent<PurchaseRequisitionCreateCommand> {
    public PrCreateEvent(Long companyId, PurchaseRequisitionCreateCommand data) {
        super(companyId, data);
    }
}
