package com.xdp.dto;

import com.xdp.model.Budget;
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
    private Long organizationId; // Phong ban
    private Integer startYear; // bat dau tu năm
    private Integer year;
    private BigDecimal estimatedAmount;
    private Long fundingSourceId;
    private Long classify;
    private String contractId;
    private Long budgetPlanId;
    private Date executionStartDate;
    private Date executionEndDate;
    private Long processInstanceId;
    private String ppState;
    private String state;
    private Long departmentId;
    private String departmentCode;

    private List<ProcurementPlanItemDto> listProcurementPlanItem;
    private List<Budget> listBudget;
    private String organizationName;
}
