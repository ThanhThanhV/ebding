package com.xdp.event;

import com.xdp.dto.BpCreateOrUpdateDto;
import com.xdp.dto.VspPartCreateDto;
import com.xdp.event.common.GenericInternalEvent;
import lombok.EqualsAndHashCode;
import lombok.ToString;

@ToString(callSuper = true)
@EqualsAndHashCode(callSuper = true)
public class VspPartCreateUpdateEvent extends GenericInternalEvent<VspPartCreateDto> {
    public VspPartCreateUpdateEvent(Long companyId, VspPartCreateDto data) {
        super(companyId, data);
    }
}
