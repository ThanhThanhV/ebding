package com.xdp.event;

import com.xdp.dto.PurchaseRequisitionCreateDto;
import com.xdp.event.common.GenericInternalEvent;
import lombok.EqualsAndHashCode;
import lombok.ToString;

@ToString(callSuper = true)
@EqualsAndHashCode(callSuper = true)
public class PrCreateEvent extends GenericInternalEvent<PurchaseRequisitionCreateDto> {
    public PrCreateEvent(Long companyId, PurchaseRequisitionCreateDto data) {
        super(companyId, data);
    }
}
