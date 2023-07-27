package com.xdp.event;


@SuppressWarnings("serial")
public class AsyncAfterChangeStateEvent extends AsyncCommonEvent {

    public AsyncAfterChangeStateEvent(Object source, Long companyId, int loop, String eventKey, Object data) {
        super(source, companyId, loop, eventKey, data);
    }
}
