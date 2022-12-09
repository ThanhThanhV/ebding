package com.xdp.event;

import com.xdp.dto.RequestForQuotationCreateDto;
import com.xdp.event.common.GenericInternalEvent;
import lombok.EqualsAndHashCode;
import lombok.ToString;

@ToString(callSuper = true)
@EqualsAndHashCode(callSuper = true)
public class RfqCreateEvent extends GenericInternalEvent<RequestForQuotationCreateDto> {
    public RfqCreateEvent(Long companyId, RequestForQuotationCreateDto data) {
        super(companyId, data);
    }
}
