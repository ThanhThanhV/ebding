package com.xdp.event;

import com.xdp.dto.RequestForQuotationCreateDto;
import com.xdp.event.common.GenericInternalEvent;
import com.xdp.model.BiddingPackageVendor;
import lombok.EqualsAndHashCode;
import lombok.ToString;
import org.springframework.context.ApplicationEvent;

public class VerifyVendorEvent extends GenericInternalEvent<Object> {
    public VerifyVendorEvent(Long companyId, Object data) {
        super(companyId, data);
    }
}
