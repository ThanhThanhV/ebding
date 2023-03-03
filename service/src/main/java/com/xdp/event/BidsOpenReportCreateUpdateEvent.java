package com.xdp.event;

import com.xdp.dto.BidsOpenReportCreateUpdateDto;
import com.xdp.event.common.GenericInternalEvent;
import lombok.EqualsAndHashCode;
import lombok.ToString;

@ToString(callSuper = true)
@EqualsAndHashCode(callSuper = true)
public class BidsOpenReportCreateUpdateEvent extends GenericInternalEvent<BidsOpenReportCreateUpdateDto> {
    public BidsOpenReportCreateUpdateEvent(Long companyId, BidsOpenReportCreateUpdateDto data) {
        super(companyId, data);
    }
}
