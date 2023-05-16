package com.xdp.event;

import org.apache.poi.ss.formula.functions.T;

@SuppressWarnings("serial")
public class AsyncHandleEOEvent extends AsyncCommonEvent {

    public AsyncHandleEOEvent(Object source, Long companyId, String eventKey, T data) {
        super(source, companyId, eventKey, data);
    }
}
