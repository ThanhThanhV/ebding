package com.xdp.event;

@SuppressWarnings("serial")
public class AsyncMoveBidsEvent extends AsyncCommonEvent {

    public AsyncMoveBidsEvent(Object source, Long companyId, int loop, String eventKey, Object data) {
        super(source, companyId, loop, eventKey, data);
    }
}
