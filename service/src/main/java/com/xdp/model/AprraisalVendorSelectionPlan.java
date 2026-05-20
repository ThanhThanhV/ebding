package com.xdp.model;

import com.xdp.dto.AppraisalDto;
import com.xdp.event.AuditTrailListener;
import com.xdp.event.ChangeBidStateListener;
import com.xdp.lib.annotation.IdSnowflake;
import com.xdp.workflow.sdk.model.WorkflowProcess;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;
import org.hibernate.annotations.UuidGenerator;
import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.SQLRestriction;

import java.time.Instant;

@EntityListeners({AuditTrailListener.class, ChangeBidStateListener.class})
@Entity
@Data
@SuperBuilder
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(callSuper = false)
@Table(name = "aprraisal_vendor_selection_plan")
@SQLDelete(sql = "UPDATE {h-schema}aprraisal_vendor_selection_plan SET status = 0 WHERE id=? AND version = ?")
@SQLRestriction("status <> 0")
public class AprraisalVendorSelectionPlan extends ExPersistableEntity<Long> implements WorkflowProcess {
    @Id
    @IdSnowflake
    @GeneratedValue(generator = "id")
    private Long id;
    private String code;
    private String name;
    private Long vendorSelectionPlanId;
    private Boolean isWorkScope;
    private Boolean isCostEstimate;
    private Boolean isFundingSource;
    private Boolean isDepartmentProcurement;
    private String otherContent;
    @Column(columnDefinition = "TEXT")
    private String description;
    private String authorizationLevel;

    private String state;
    private String avspState;
    private Long processInstanceId;

    public static AprraisalVendorSelectionPlan of(Long cid, String uid, AppraisalDto dto) {
        return AprraisalVendorSelectionPlan.builder()
                .id(dto.getId() == null ? null : dto.getId())
                .companyId(dto.getCompanyId() == null ? cid : dto.getCompanyId())
                .createBy(dto.getCreateBy() == null ? uid : dto.getCreateBy())
                .createDate(dto.getCreateDate() == null ? Instant.now() : dto.getCreateDate())
                .updateBy(dto.getUpdateBy() == null ? uid : dto.getUpdateBy())
                .modifiedDate(dto.getModifiedDate() == null ? Instant.now() : dto.getModifiedDate())
                .status(dto.getStatus() == null ? 1 : dto.getStatus())
                .code(dto.getCode())
                .name(dto.getName())
                .state(dto.getState() == null ? "INIT" : dto.getState())
                .avspState(dto.getAvspState() == null ? "NEW" : dto.getAvspState())
                .processInstanceId(dto.getProcessInstanceId())
                .vendorSelectionPlanId(dto.getVendorSelectionPlanId())
                .isWorkScope(dto.getIsWorkScope())
                .isCostEstimate(dto.getIsCostEstimate())
                .isFundingSource(dto.getIsFundingSource())
                .isDepartmentProcurement(dto.getIsDepartmentProcurement())
                .otherContent(dto.getOtherContent())
                .description(dto.getDescription())
                .authorizationLevel(dto.getAuthorizationLevel())
                .build();
    }


    public static AppraisalDto toDto(Long cid, String uid, AprraisalVendorSelectionPlan request) {
        return AppraisalDto.builder()
                .id(request.getId() == null ? null : request.getId())
                .companyId(request.getCompanyId() == null ? cid : request.getCompanyId())
                .createBy(request.getCreateBy() == null ? uid : request.getCreateBy())
                .createDate(request.getCreateDate() == null ? Instant.now() : request.getCreateDate())
                .updateBy(request.getUpdateBy() == null ? uid : request.getUpdateBy())
                .modifiedDate(request.getModifiedDate() == null ? Instant.now() : request.getModifiedDate())
                .status(request.getStatus() == null ? 1 : request.getStatus())
                .code(request.getCode())
                .name(request.getName())
                .state(request.getState())
                .avspState(request.getAvspState())
                .processInstanceId(request.getProcessInstanceId())
                .vendorSelectionPlanId(request.getVendorSelectionPlanId())
                .isWorkScope(request.getIsWorkScope())
                .isCostEstimate(request.getIsCostEstimate())
                .isFundingSource(request.getIsFundingSource())
                .isDepartmentProcurement(request.getIsDepartmentProcurement())
                .otherContent(request.getOtherContent())
                .description(request.getDescription())
                .authorizationLevel(request.getAuthorizationLevel())
                .build();
    }
}

