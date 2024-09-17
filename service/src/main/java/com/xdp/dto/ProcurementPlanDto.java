package com.xdp.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.xdp.model.ProcurementPlanItem;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ProcurementPlanDto {

    private Long id;
    private String planName;
    private String planCode;
    private String year;
    private BigDecimal estimatedAmount;
    private String fundingSourceId;
    private String responsibleUnitId;
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd")
    private Date executionStartDate;
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd")
    private Date executionEndDate;
    private Long processInstanceId;
    private String state;
    private List<ProcurementPlanItem> listProcurementPlanItem;
}
