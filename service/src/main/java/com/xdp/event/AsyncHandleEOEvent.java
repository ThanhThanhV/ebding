package com.xdp.event;

import org.apache.poi.ss.formula.functions.T;

@SuppressWarnings("serial")
public class AsyncHandleEOEvent extends AsyncCommonEvent {

    public AsyncHandleEOEvent(Object source, Long companyId, int loop, String eventKey, T data) {
        super(source, companyId, loop, eventKey, data);
    }
}
