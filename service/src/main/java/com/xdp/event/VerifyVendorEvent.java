package com.xdp.event;

import com.xdp.dto.RequestForQuotationCreateDto;
import com.xdp.event.common.GenericInternalEvent;
import com.xdp.model.BiddingPackageVendor;
import lombok.EqualsAndHashCode;
import lombok.ToString;
import org.springframework.context.ApplicationEvent;

public class VerifyVendorEvent extends ApplicationEvent {
    public VerifyVendorEvent(BiddingPackageVendor source, Long companyId, Object data) {
        super(source);
//        super(companyId, data);
    }
}
