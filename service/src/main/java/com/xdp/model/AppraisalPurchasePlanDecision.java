package com.xdp.model;

import com.xdp.dto.AppraisalDto;
import com.xdp.dto.AppraisalPurchasePlanDecisionDto;
import com.xdp.event.AuditTrailListener;
import com.xdp.workflow.sdk.model.WorkflowProcess;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;
import org.hibernate.annotations.GenericGenerator;
import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.Where;

import java.util.Date;

@EntityListeners(AuditTrailListener.class)
@Entity
@Data
@SuperBuilder
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(callSuper = false)
@Table(name = "appraisal_purchase_plan_decision")
@SQLDelete(sql = "UPDATE {h-schema}appraisal_purchase_plan_decision SET status = 0 WHERE id=? AND version = ?")
@Where(clause="status <> 0")
public class AppraisalPurchasePlanDecision extends ExPersistableEntity<Long> {
    @Id
    @GenericGenerator(name = "id", strategy = "com.xdp.lib.generator.SnowflakeId")
    @GeneratedValue(generator = "id")
    private Long id;
    private Long appraisalVendorSelectionPlanId;
    private String type;
    private String decisionId;

    public static AppraisalPurchasePlanDecision of(Long cid, String uid, AppraisalPurchasePlanDecisionDto dto) {
        return AppraisalPurchasePlanDecision.builder()
                .id(dto.getId() == null ? null : dto.getId())
                .companyId(dto.getCompanyId() == null ? cid : dto.getCompanyId())
                .createBy(dto.getCreateBy() == null ? uid : dto.getCreateBy())
                .createDate(dto.getCreateDate() == null ? new Date() : dto.getCreateDate())
                .updateBy(dto.getUpdateBy() == null ? uid : dto.getUpdateBy())
                .modifiedDate(dto.getModifiedDate() == null ? new Date() : dto.getModifiedDate())
                .status(dto.getStatus() == null ? 1 : dto.getStatus())
                .appraisalVendorSelectionPlanId(dto.getAppraisalVendorSelectionPlanId())
                .type(dto.getType())
                .decisionId(dto.getDecisionId())
                .build();
    }


    public static AppraisalPurchasePlanDecisionDto toDto(Long cid, String uid, AppraisalPurchasePlanDecision request) {
        return AppraisalPurchasePlanDecisionDto.builder()
                .id(request.getId() == null ? null : request.getId())
                .companyId(request.getCompanyId() == null ? cid : request.getCompanyId())
                .createBy(request.getCreateBy() == null ? uid : request.getCreateBy())
                .createDate(request.getCreateDate() == null ? new Date() : request.getCreateDate())
                .updateBy(request.getUpdateBy() == null ? uid : request.getUpdateBy())
                .modifiedDate(request.getModifiedDate() == null ? new Date() : request.getModifiedDate())
                .status(request.getStatus() == null ? 1 : request.getStatus())
                .appraisalVendorSelectionPlanId(request.getAppraisalVendorSelectionPlanId())
                .type(request.getType())
                .decisionId(request.getDecisionId())
                .build();
    }
}

