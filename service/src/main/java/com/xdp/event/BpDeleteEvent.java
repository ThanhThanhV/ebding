package com.xdp.event;

import com.xdp.dto.BpDeleteDto;
import com.xdp.event.common.GenericInternalEvent;
import lombok.EqualsAndHashCode;
import lombok.ToString;

@ToString(callSuper = true)
@EqualsAndHashCode(callSuper = true)
public class BpDeleteEvent extends GenericInternalEvent<BpDeleteDto> {
    public BpDeleteEvent(Long companyId, BpDeleteDto data) {
        super(companyId, data);
    }
}
