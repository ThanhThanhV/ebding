package com.xdp.event;

import com.xdp.dto.BpStateChangeDto;
import com.xdp.event.common.GenericInternalEvent;
import lombok.EqualsAndHashCode;
import lombok.ToString;

@ToString(callSuper = true)
@EqualsAndHashCode(callSuper = true)
public class BpStateChangeEvent extends GenericInternalEvent<BpStateChangeDto> {
    public BpStateChangeEvent(Long companyId, BpStateChangeDto data) {
        super(companyId, data);
    }
}
