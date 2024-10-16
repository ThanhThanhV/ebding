package com.xdp.event;

import com.xdp.dto.BpCreateOrUpdateDto;
import com.xdp.dto.CostEstimateDto;
import com.xdp.dto.CostEstimatingDto;
import com.xdp.event.common.GenericInternalEvent;
import lombok.EqualsAndHashCode;
import lombok.ToString;

@ToString(callSuper = true)
@EqualsAndHashCode(callSuper = true)
public class CostEstimatingCreateOrUpdateFromBpEvent extends GenericInternalEvent<CostEstimatingDto> {
    public CostEstimatingCreateOrUpdateFromBpEvent(Long companyId, CostEstimatingDto data) {
        super(companyId, data);
    }
}
