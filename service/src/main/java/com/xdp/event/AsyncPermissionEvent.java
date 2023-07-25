package com.xdp.event;

@SuppressWarnings("serial")
public class AsyncPermissionEvent extends AsyncCommonEvent {

    public AsyncPermissionEvent(Object source, Long companyId, int loop, String eventKey, Object data) {
        super(source, companyId, loop, eventKey, data);
    }
}
