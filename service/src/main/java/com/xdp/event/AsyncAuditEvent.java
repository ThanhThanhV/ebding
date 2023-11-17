package com.xdp.event;


@SuppressWarnings("serial")
public class AsyncAuditEvent extends AsyncCommonEvent {

    public AsyncAuditEvent(Object source, Long companyId, int loop, String eventKey, Object data) {
        super(source, companyId, loop, eventKey, data);
    }
}
