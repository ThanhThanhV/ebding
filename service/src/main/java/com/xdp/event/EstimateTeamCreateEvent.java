package com.xdp.event;

import com.xdp.dto.EstimateTeamDto;
import com.xdp.event.common.GenericInternalEvent;
import lombok.EqualsAndHashCode;
import lombok.ToString;

@ToString(callSuper = true)
@EqualsAndHashCode(callSuper = true)
public class EstimateTeamCreateEvent extends GenericInternalEvent<EstimateTeamDto> {
    public EstimateTeamCreateEvent(Long companyId, EstimateTeamDto data) {
        super(companyId, data);
    }
}
