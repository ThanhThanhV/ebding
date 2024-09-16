package com.xdp.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.log4j.Log4j2;

import java.math.BigDecimal;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Log4j2
public class ProcurementPlanDto {
    private String id;

    private String procurementPlanCode;

    private String procurementPlanName;

    private String year;

    private BigDecimal estimatedAmount;

    private String fundingSourceId;

    private String responsibleUnitId;

    private String createBy;

    private Integer status;
}
