package com.xdp.event;

import org.springframework.context.ApplicationEvent;

@SuppressWarnings("serial")
public class AsyncTestEvent extends ApplicationEvent {

    /**
     * Create a new {@code ApplicationEvent}.
     *
     * @param source the object on which the event initially occurred or with
     *               which the event is associated (never {@code null})
     */
    public AsyncTestEvent(Object source) {
        super(source);
    }
}
