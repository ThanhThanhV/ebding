package com.xdp.event;

import com.xdp.dto.EaCreateUpdateDto;
import com.xdp.event.common.GenericInternalEvent;
import lombok.EqualsAndHashCode;
import lombok.ToString;

@ToString(callSuper = true)
@EqualsAndHashCode(callSuper = true)
public class EaCreateUpdateEvent extends GenericInternalEvent<EaCreateUpdateDto> {
    public EaCreateUpdateEvent(Long companyId, EaCreateUpdateDto data) {
        super(companyId, data);
    }
}
