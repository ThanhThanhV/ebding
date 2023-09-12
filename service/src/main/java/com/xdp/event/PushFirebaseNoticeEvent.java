package com.xdp.event;

import com.xdp.dto.BpCreateOrUpdateDto;
import com.xdp.dto.FirebaseDto;
import com.xdp.event.common.GenericInternalEvent;
import lombok.EqualsAndHashCode;
import lombok.ToString;

@ToString(callSuper = true)
@EqualsAndHashCode(callSuper = true)
public class PushFirebaseNoticeEvent extends GenericInternalEvent<FirebaseDto> {
    public PushFirebaseNoticeEvent(Long companyId, FirebaseDto data) {
        super(companyId, data);
    }
}
