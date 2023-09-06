package com.xdp.event;


@SuppressWarnings("serial")
public class AsyncCompleteCheckListEvent extends AsyncCommonEvent {

    public AsyncCompleteCheckListEvent(Object source, Long companyId, int loop, String eventKey, Object data) {
        super(source, companyId, loop, eventKey, data);
    }
}
