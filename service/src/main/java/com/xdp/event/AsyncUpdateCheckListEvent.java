package com.xdp.event;


@SuppressWarnings("serial")
public class AsyncUpdateCheckListEvent extends AsyncCommonEvent {

    public AsyncUpdateCheckListEvent(Object source, Long companyId, int loop, String eventKey, Object data) {
        super(source, companyId, loop, eventKey, data);
    }
}
