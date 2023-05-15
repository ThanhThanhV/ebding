package com.xdp.event;

import org.apache.poi.ss.formula.functions.T;
import org.springframework.context.ApplicationEvent;

@SuppressWarnings("serial")
public class AsyncCommonEvent extends ApplicationEvent {

    /**
     * Create a new {@code ApplicationEvent}.
     *
     * @param source the object on which the event initially occurred or with
     *               which the event is associated (never {@code null})
     */
    private final T data;
    private final Long companyId;
    private final String eventKey;

    public AsyncCommonEvent(Object source, Long companyId, String eventKey, T data) {
        super(source);
        this.companyId = companyId;
        this.eventKey = eventKey;
        this.data = data;
    }
}
