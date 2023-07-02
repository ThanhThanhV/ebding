package com.xdp.event;

@SuppressWarnings("serial")
public class AsyncVerifyVendorEvent extends AsyncCommonEvent {

    public AsyncVerifyVendorEvent(Object source, Long companyId, int loop, String eventKey, Object data) {
        super(source, companyId, loop, eventKey, data);
    }
}
