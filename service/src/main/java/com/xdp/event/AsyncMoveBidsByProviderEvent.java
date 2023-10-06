package com.xdp.event;

@SuppressWarnings("serial")
public class AsyncMoveBidsByProviderEvent extends AsyncCommonEvent {

    public AsyncMoveBidsByProviderEvent(Object source, Long companyId, int loop, String eventKey, Object data) {
        super(source, companyId, loop, eventKey, data);
    }
}
