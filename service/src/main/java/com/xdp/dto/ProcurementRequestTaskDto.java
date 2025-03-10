package com.xdp.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ProcurementRequestTaskDto {
    private Long id;

    private String process;

    private String required;

    private String requestId;

    private String responsibleId;

    private String handlerId;

    private String supervisorId;

    private Date startDate;

    private Date endDate;
    private Long procurementRequestId;

}
