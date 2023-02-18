package com.xdp.event;

import com.xdp.dto.EaCreateDto;
import com.xdp.event.common.GenericInternalEvent;
import lombok.EqualsAndHashCode;
import lombok.ToString;

@ToString(callSuper = true)
@EqualsAndHashCode(callSuper = true)
public class EaCreateEvent extends GenericInternalEvent<EaCreateDto> {
    public EaCreateEvent(Long companyId, EaCreateDto data) {
        super(companyId, data);
    }
}
