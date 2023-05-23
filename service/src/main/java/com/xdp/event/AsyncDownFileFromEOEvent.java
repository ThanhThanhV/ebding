package com.xdp.event;

import org.apache.poi.ss.formula.functions.T;
import org.springframework.context.ApplicationEvent;

@SuppressWarnings("serial")
public class AsyncDownFileFromEOEvent extends AsyncCommonEvent {

    public AsyncDownFileFromEOEvent(Object source, Long companyId, int loop, String eventKey, Object data) {
        super(source, companyId, loop, eventKey, data);
    }
}
