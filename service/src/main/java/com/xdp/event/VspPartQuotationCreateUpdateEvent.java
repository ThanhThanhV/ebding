package com.xdp.event;

import com.xdp.dto.VspPartCreateDto;
import com.xdp.event.common.GenericInternalEvent;
import lombok.EqualsAndHashCode;
import lombok.ToString;

@ToString(callSuper = true)
@EqualsAndHashCode(callSuper = true)
public class VspPartQuotationCreateUpdateEvent extends GenericInternalEvent<VspPartCreateDto> {
    public VspPartQuotationCreateUpdateEvent(Long companyId, VspPartCreateDto data) {
        super(companyId, data);
    }
}
