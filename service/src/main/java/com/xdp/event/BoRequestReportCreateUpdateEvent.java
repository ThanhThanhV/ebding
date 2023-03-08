package com.xdp.event;

import com.xdp.dto.BidsOpenReportCreateUpdateDto;
import com.xdp.dto.BoRequestReportCreateUpdateDto;
import com.xdp.event.common.GenericInternalEvent;
import lombok.EqualsAndHashCode;
import lombok.ToString;

@ToString(callSuper = true)
@EqualsAndHashCode(callSuper = true)
public class BoRequestReportCreateUpdateEvent  extends GenericInternalEvent<BoRequestReportCreateUpdateDto> {
    public BoRequestReportCreateUpdateEvent(Long companyId, BoRequestReportCreateUpdateDto data) {
        super(companyId, data);
    }
}
