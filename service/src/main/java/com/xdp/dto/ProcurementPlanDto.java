package com.xdp.dto;

import com.xdp.model.Budget;
import com.xdp.model.ProcurementPlanItem;

import com.xdp.utils.constant.Constants;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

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
    private Instant executionStartDate;
    private Instant executionEndDate;
    private Long processInstanceId;
    private String ppState;
    private String state;
    private Long departmentId;
    private String departmentCode;

    private List<ProcurementPlanItemDto> listProcurementPlanItem;
    private List<Budget> listBudget;
    private String organizationName;

    @Schema(description = "Workflow Config")
    @Builder.Default
    Map<String, Object> workflowConfig = new HashMap<>();

    public void buildConfigWorkflow() {
        if (workflowConfig == null) {
            workflowConfig = new HashMap<>();
        }
        workflowConfig.put("refApp", Constants.APPLICATION);
        workflowConfig.put("refEntity", Constants.Entity.procurement_plan.getValue());
        workflowConfig.put("refType", Constants.Entity.procurement_plan.getValue());
        workflowConfig.put("refId", getId());
    }
}
