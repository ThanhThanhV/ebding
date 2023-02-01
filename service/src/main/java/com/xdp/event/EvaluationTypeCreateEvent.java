package com.xdp.event;

import com.xdp.dto.EvaluationTypeCreateDto;
import com.xdp.event.common.GenericInternalEvent;
import lombok.EqualsAndHashCode;
import lombok.ToString;

@ToString(callSuper = true)
@EqualsAndHashCode(callSuper = true)
public class EvaluationTypeCreateEvent extends GenericInternalEvent<EvaluationTypeCreateDto> {
    public EvaluationTypeCreateEvent(Long companyId, EvaluationTypeCreateDto data) {
        super(companyId, data);
    }
}
