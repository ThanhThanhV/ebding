package com.xdp.event;

@SuppressWarnings("serial")
public class AsyncRevertPrEvent extends AsyncCommonEvent {

    public AsyncRevertPrEvent(Object source, Long companyId, int loop, String eventKey, Object data) {
        super(source, companyId, loop, eventKey, data);
    }
}
