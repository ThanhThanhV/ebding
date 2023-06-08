package com.xdp.event;

import com.xdp.dto.VspPartCreateDto;
import com.xdp.event.common.GenericInternalEvent;
import lombok.EqualsAndHashCode;
import lombok.ToString;

import java.util.List;

@ToString(callSuper = true)
@EqualsAndHashCode(callSuper = true)
public class VspPartQuotationCreateUpdateEvent extends GenericInternalEvent<List<VspPartCreateDto>> {
    public VspPartQuotationCreateUpdateEvent(Long companyId, List<VspPartCreateDto> data) {
        super(companyId, data);
    }
}
