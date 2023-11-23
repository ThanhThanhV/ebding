package com.xdp.event;


@SuppressWarnings("serial")
public class AsyncRemindJobEvent extends AsyncCommonEvent {

    public AsyncRemindJobEvent(Object source, Long companyId, int loop, String eventKey, Object data) {
        super(source, companyId, loop, eventKey, data);
    }
}
