package com.xdp.event;

import lombok.Getter;
import lombok.Setter;
import org.springframework.context.ApplicationEvent;

@Getter
@Setter
public class AsyncBidPackageEvent extends ApplicationEvent {

    protected final String state;
    protected final String packageId;
    protected final String packageCode;
    protected final Long companyId;
    protected final String eventName;


    public AsyncBidPackageEvent(Object source,
                                String state,
                                Long companyId,
                                String packageId,
                                String packageCode,
                                String eventName) {
        super(source);
        this.state = state;
        this.companyId = companyId;
        this.packageId = packageId;
        this.packageCode = packageCode;
        this.eventName = eventName;
    }


}
