package com.xdp.event;

import org.apache.poi.ss.formula.functions.T;
import org.springframework.context.ApplicationEvent;

@SuppressWarnings("serial")
public class AsyncDownFileFromEOEvent extends AsyncCommonEvent {

    public AsyncDownFileFromEOEvent(Object source, Long companyId, String eventKey, T data) {
        super(source, companyId, eventKey, data);
    }
}
