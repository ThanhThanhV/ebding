package com.xdp.event;


@SuppressWarnings("serial")
public class AsyncCreateCheckListEvent extends AsyncCommonEvent {

    public AsyncCreateCheckListEvent(Object source, Long companyId, int loop, String eventKey, Object data) {
        super(source, companyId, loop, eventKey, data);
    }
}
