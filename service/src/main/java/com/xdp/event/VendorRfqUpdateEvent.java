package com.xdp.event;

import com.xdp.dto.VendorRfqUpdateDto;
import com.xdp.event.common.GenericInternalEvent;
import lombok.EqualsAndHashCode;
import lombok.ToString;

@ToString(callSuper = true)
@EqualsAndHashCode(callSuper = true)
public class VendorRfqUpdateEvent extends GenericInternalEvent<VendorRfqUpdateDto> {
    public VendorRfqUpdateEvent(Long companyId, VendorRfqUpdateDto data) {
        super(companyId, data);
    }
}
