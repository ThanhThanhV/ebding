package com.xdp.event;




@SuppressWarnings("serial")
public class AsyncChangeExtensionLetterEvent extends AsyncCommonEvent {

    public AsyncChangeExtensionLetterEvent(Object source, Long companyId, int loop, String eventKey, Object data) {
        super(source, companyId, loop, eventKey, data);
    }
}
