package com.xdp.event;

import com.xdp.dto.BpDeleteDto;
import com.xdp.dto.PolicyAndDeployNoticeDto;
import com.xdp.event.common.GenericInternalEvent;
import lombok.EqualsAndHashCode;
import lombok.ToString;

@ToString(callSuper = true)
@EqualsAndHashCode(callSuper = true)
public class PolicyAnDeployEvent extends GenericInternalEvent<PolicyAndDeployNoticeDto> {
    public PolicyAnDeployEvent(Long companyId, PolicyAndDeployNoticeDto data) {
        super(companyId, data);
    }
}
