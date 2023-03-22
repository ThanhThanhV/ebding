package com.xdp.event;

import com.xdp.dto.DecideCreateDto;
import com.xdp.dto.EaCreateDto;
import com.xdp.event.common.GenericInternalEvent;
import lombok.EqualsAndHashCode;
import lombok.ToString;

@ToString(callSuper = true)
@EqualsAndHashCode(callSuper = true)
public class DecideCreateAfterSignOffEvent extends GenericInternalEvent<DecideCreateDto> {
    public DecideCreateAfterSignOffEvent(Long companyId, DecideCreateDto data) {
        super(companyId, data);
    }
}
