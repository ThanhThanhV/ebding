package com.xdp.event.common;

public interface InternalEventListener<T extends GenericInternalEvent>{
    void onEvent(T event);
}
