package com.xdp.event;


@SuppressWarnings("serial")
public class AsyncCompleteAndCreateCheckListEvent extends AsyncCommonEvent {

    public AsyncCompleteAndCreateCheckListEvent(Object source, Long companyId, int loop, String eventKey, Object data) {
        super(source, companyId, loop, eventKey, data);
    }
}
