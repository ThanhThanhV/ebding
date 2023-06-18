package com.xdp.event;

import com.xdp.dto.DecideCreateDto;

import java.util.HashMap;

@SuppressWarnings("serial")
public class AsyncAdjustAmountEvent extends AsyncCommonEvent {

    public AsyncAdjustAmountEvent(Object source, Long companyId, int loop, String eventKey, HashMap<String, Object> data) {
        super(source, companyId, loop, eventKey, data);
    }
}
