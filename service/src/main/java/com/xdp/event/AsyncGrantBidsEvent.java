package com.xdp.event;

@SuppressWarnings("serial")
public class AsyncGrantBidsEvent extends AsyncCommonEvent {

    public AsyncGrantBidsEvent(Object source, Long companyId, int loop, String eventKey, Object data) {
        super(source, companyId, loop, eventKey, data);
    }
}
