package com.xdp.event;

import com.xdp.dto.BpCreateOrUpdateDto;
import com.xdp.dto.FirebaseDto;
import com.xdp.event.common.GenericInternalEvent;
import lombok.EqualsAndHashCode;
import lombok.ToString;

@ToString(callSuper = true)
@EqualsAndHashCode(callSuper = true)
public class PushFirebaseNoticeEvent extends AsyncCommonEvent {
    public PushFirebaseNoticeEvent(Object source, Long companyId, int loop, String eventKey, Object data) {
        super(source, companyId, loop, eventKey, data);
    }
}
