package com.xdp.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.List;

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

    private List<String> handlerId;

    private List<String> supervisorId;

    private Instant startDate;

    private Instant endDate;
    private Long procurementRequestId;

}
