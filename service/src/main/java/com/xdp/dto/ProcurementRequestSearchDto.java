package com.xdp.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.joda.time.DateTime;
import org.springframework.data.domain.Pageable;

import java.time.Instant;
import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ProcurementRequestSearchDto {
    private List<String> prState;
    private List<String> capitalSourceId;
    private List<String> requestUnitId;
    private List<String> priorityId;
    private List<String> createdBys;
    private List<String> orderTypeIds;
    private String search;
    private Instant fromDueDate;
    private Instant toDueDate;

}
