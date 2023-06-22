package com.xdp.event;

import com.xdp.dto.DecideCreateDto;
import com.xdp.event.AsyncCommonEvent;

@SuppressWarnings("serial")
public class AsyncGrandBidsEvent extends AsyncCommonEvent {

    public AsyncGrandBidsEvent(Object source, Long companyId, int loop, String eventKey, Object data) {
        super(source, companyId, loop, eventKey, data);
    }
}
