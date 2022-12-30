package com.xdp.event;

import com.xdp.dto.BpCreateOrUpdateDto;
import com.xdp.event.common.GenericInternalEvent;
import lombok.EqualsAndHashCode;
import lombok.ToString;

@ToString(callSuper = true)
@EqualsAndHashCode(callSuper = true)
public class BpCreateOrUpdateEvent extends GenericInternalEvent<BpCreateOrUpdateDto> {
    public BpCreateOrUpdateEvent(Long companyId, BpCreateOrUpdateDto data) {
        super(companyId, data);
    }
}
