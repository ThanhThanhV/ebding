package com.xdp.event;

import com.xdp.dto.BiddingPackageCreateDto;
import com.xdp.event.common.GenericInternalEvent;
import lombok.EqualsAndHashCode;
import lombok.ToString;

@ToString(callSuper = true)
@EqualsAndHashCode(callSuper = true)
public class BiddingPackageCreateEvent extends GenericInternalEvent<BiddingPackageCreateDto> {
    public BiddingPackageCreateEvent(Long companyId, BiddingPackageCreateDto data) {
        super(companyId, data);
    }
}
