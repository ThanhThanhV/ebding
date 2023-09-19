package com.xdp.event;

@SuppressWarnings("serial")
public class AsyncChangeBuyerEvent extends AsyncCommonEvent {

    public AsyncChangeBuyerEvent(Object source, Long companyId, int loop, String eventKey, Object data) {
        super(source, companyId, loop, eventKey, data);
    }
}
