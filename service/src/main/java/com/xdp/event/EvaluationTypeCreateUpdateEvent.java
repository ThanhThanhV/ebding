package com.xdp.event;

import com.xdp.dto.EvaluationTypeCreateUpdateDto;
import com.xdp.event.common.GenericInternalEvent;
import lombok.EqualsAndHashCode;
import lombok.ToString;

@ToString(callSuper = true)
@EqualsAndHashCode(callSuper = true)
public class EvaluationTypeCreateUpdateEvent extends GenericInternalEvent<EvaluationTypeCreateUpdateDto> {
    public EvaluationTypeCreateUpdateEvent(Long companyId, EvaluationTypeCreateUpdateDto data) {
        super(companyId, data);
    }
}
