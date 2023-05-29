package com.xdp.event;

import com.xdp.dto.DecideCreateDto;

@SuppressWarnings("serial")
public class AsyncCreateDecisionEvent extends AsyncCommonEvent {

    public AsyncCreateDecisionEvent(Object source, Long companyId, int loop, String eventKey, DecideCreateDto data) {
        super(source, companyId, loop, eventKey, data);
    }
}
