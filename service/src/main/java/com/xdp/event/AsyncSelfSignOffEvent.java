package com.xdp.event;

@SuppressWarnings("serial")
public class AsyncSelfSignOffEvent extends AsyncCommonEvent {

    public AsyncSelfSignOffEvent(Object source, Long companyId, int loop, String eventKey, Object data) {
        super(source, companyId, loop, eventKey, data);
    }
}
