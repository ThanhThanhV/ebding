package com.xdp.dto;

import com.xdp.model.ProcurementPlan;
import com.xdp.model.ProcurementPlanItem;
import jakarta.persistence.Column;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.GenericGenerator;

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
    private Integer year;
    private BigDecimal estimatedAmount;
    private Long fundingSourceId;
    private Long classify;
    private Long contractId;
    private Long budgetPlanId;
    private Date executionStartDate;
    private Date executionEndDate;
    private Long processInstanceId;
    private String state;
    private Long departmentId;
    private List<ProcurementPlanItem> listProcurementPlanItem;
}
