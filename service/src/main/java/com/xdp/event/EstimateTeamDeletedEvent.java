package com.xdp.event;

import com.xdp.dto.EstimateTeamDto;
import com.xdp.event.common.GenericInternalEvent;
import lombok.EqualsAndHashCode;
import lombok.ToString;

@ToString(callSuper = true)
@EqualsAndHashCode(callSuper = true)
public class EstimateTeamDeletedEvent extends GenericInternalEvent<EstimateTeamDto> {
    public EstimateTeamDeletedEvent(Long companyId, EstimateTeamDto data) {
        super(companyId, data);
    }
}
