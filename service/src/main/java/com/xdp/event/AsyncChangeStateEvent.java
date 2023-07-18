package com.xdp.event;


@SuppressWarnings("serial")
public class AsyncChangeStateEvent extends AsyncCommonEvent {

    public AsyncChangeStateEvent(Object source, Long companyId, int loop, String eventKey, Object data) {
        super(source, companyId, loop, eventKey, data);
    }
}
