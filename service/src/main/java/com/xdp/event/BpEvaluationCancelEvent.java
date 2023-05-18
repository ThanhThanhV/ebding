package com.xdp.event;

import com.xdp.dto.BpEvaluationCancelDto;
import com.xdp.event.common.GenericInternalEvent;
import lombok.EqualsAndHashCode;
import lombok.ToString;

@ToString(callSuper = true)
@EqualsAndHashCode(callSuper = true)
public class BpEvaluationCancelEvent extends GenericInternalEvent<BpEvaluationCancelDto> {
    public BpEvaluationCancelEvent(Long companyId, BpEvaluationCancelDto data) {
        super(companyId, data);
    }
}
