package com.xdp.event;

@SuppressWarnings("serial")
public class AsyncUpdateBuyerForPREvent extends AsyncCommonEvent {

    public AsyncUpdateBuyerForPREvent(Object source, Long companyId, int loop, String eventKey, Object data) {
        super(source, companyId, loop, eventKey, data);
    }
}
