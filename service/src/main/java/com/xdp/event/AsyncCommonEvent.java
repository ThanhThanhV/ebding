package com.xdp.event;

import com.xdp.dto.FirebaseDataNotiDTO;
import org.apache.poi.ss.formula.functions.T;
import org.springframework.context.ApplicationEvent;

import java.util.Map;

@SuppressWarnings("serial")
public class AsyncCommonEvent extends ApplicationEvent {

    /**
     * Create a new {@code ApplicationEvent}.
     *
     * @param source the object on which the event initially occurred or with
     *               which the event is associated (never {@code null})
     */
    protected final Object data;
    protected final Long companyId;
    protected final String eventKey;
    protected final int loop;

    public AsyncCommonEvent(Object source, Long companyId, int loop, String eventKey, Object data) {
        super(source);
        this.companyId = companyId;
        this.loop = loop;
        this.eventKey = eventKey;
        this.data = data;
    }
}
