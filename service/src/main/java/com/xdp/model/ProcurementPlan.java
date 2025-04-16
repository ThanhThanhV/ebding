package com.xdp.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.xdp.dto.ProcurementPlanDto;
import com.xdp.dto.ProcurementPlanItemDto;
import com.xdp.lib.models.PersistableEntity;
import com.xdp.workflow.sdk.model.WorkflowProcess;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;
import org.hibernate.annotations.GenericGenerator;
import org.hibernate.annotations.Where;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

@Entity
@Data
@SuperBuilder
@AllArgsConstructor
@NoArgsConstructor
@Where(clause="status <> 0")
public class ProcurementPlan extends PersistableEntity<Long> implements WorkflowProcess {
    @Id
    @GenericGenerator(name = "id",strategy = "com.xdp.lib.generator.SnowflakeId")
    @GeneratedValue(generator = "id")
    private Long id;
    @Column
    private String planName;
    @Column
    private String planCode;
    @Column
    private Integer year;
    @Column
    private BigDecimal estimatedAmount;
    @Column
    private Long fundingSourceId;
    @Column
    private Long classify;
    @Column
    private String contractId;
    @Column
    private Long budgetPlanId;
    @Column
//    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd HH:mm:ss.SSS")
    private Date executionStartDate;
    @Column
//    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd HH:mm:ss.SSS")
    private Date executionEndDate;
    @Column
    private Long processInstanceId;
    @Column
    private String state;
    @Column
    private Long departmentId;
    @Column
    private String departmentCode;
    @Column
    private String ppState;
    @Column
    private Long organizationId; // Phong ban
    @Column
    private Integer startYear; // bat dau tu năm

    public ProcurementPlanDto toDto(ProcurementPlan procurementPlan, List<ProcurementPlanItemDto> listProcurementPlanItem
    ,List<Budget> listBudget){
        return ProcurementPlanDto.builder()
                .id(procurementPlan.getId())
                .planCode(procurementPlan.getPlanCode())
                .planName(procurementPlan.getPlanName())
                .year(procurementPlan.getYear())
                .estimatedAmount(procurementPlan.getEstimatedAmount())
                .fundingSourceId(procurementPlan.getFundingSourceId())
                .classify(procurementPlan.getClassify())
                .contractId(procurementPlan.getContractId())
                .budgetPlanId(procurementPlan.getBudgetPlanId())
                .executionStartDate(procurementPlan.getExecutionStartDate())
                .executionEndDate(procurementPlan.getExecutionEndDate())
                .processInstanceId(procurementPlan.getProcessInstanceId())
                .state(procurementPlan.getState())
                .departmentId(procurementPlan.getDepartmentId())
                .listProcurementPlanItem(listProcurementPlanItem)
                .ppState(procurementPlan.getPpState())
                .departmentCode(procurementPlan.getDepartmentCode())
                .listBudget(listBudget)
                .organizationId(procurementPlan.getOrganizationId())
                .startYear(procurementPlan.getStartYear())
                .build();
    }

}
