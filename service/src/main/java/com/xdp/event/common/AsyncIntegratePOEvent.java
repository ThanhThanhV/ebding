package com.xdp.event.common;

import com.xdp.event.AsyncCommonEvent;

@SuppressWarnings("serial")
public class AsyncIntegratePOEvent extends AsyncCommonEvent {

    public AsyncIntegratePOEvent(Object source, Long companyId, int loop, String eventKey, Object data) {
        super(source, companyId, loop, eventKey, data);
    }
}
