package com.xdp.event;

import com.xdp.dto.EvaluationTypeCreateDto;
import com.xdp.dto.EvaluationTypeUpdateDto;
import com.xdp.event.common.GenericInternalEvent;
import lombok.EqualsAndHashCode;
import lombok.ToString;

@ToString(callSuper = true)
@EqualsAndHashCode(callSuper = true)
public class EvaluationTypeUpdateEvent extends GenericInternalEvent<EvaluationTypeUpdateDto> {
    public EvaluationTypeUpdateEvent(Long companyId, EvaluationTypeUpdateDto data) {
        super(companyId, data);
    }
}
