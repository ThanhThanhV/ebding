package com.xdp.model;

import com.xdp.dto.AppraisalPurchasePlanContentDto;
import com.xdp.dto.AppraisalPurchasePlanDecisionDto;
import com.xdp.event.AuditTrailListener;
import com.xdp.lib.annotation.IdSnowflake;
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

@EntityListeners(AuditTrailListener.class)
@Entity
@Data
@SuperBuilder
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(callSuper = false)
@Table(name = "appraisal_purchase_plan_content")
//@SQLDelete(sql = "UPDATE {h-schema}appraisal_purchase_plan_content SET status = 0 WHERE id=? AND version = ?")
@SQLRestriction("status <> 0")
public class AppraisalPurchasePlanContent extends ExPersistableEntity<Long> {
    @Id
    @IdSnowflake
    @GeneratedValue(generator = "id")
    private Long id;
    private Long appraisalVendorSelectionPlanId;
    private String content;
    private Boolean isSuitableApprove;
    private Boolean isSuitableProperty;

    public static AppraisalPurchasePlanContent of(Long cid, String uid, AppraisalPurchasePlanContentDto dto) {
        return AppraisalPurchasePlanContent.builder()
                .id(dto.getId() == null ? null : dto.getId())
                .companyId(dto.getCompanyId() == null ? cid : dto.getCompanyId())
                .createBy(dto.getCreateBy() == null ? uid : dto.getCreateBy())
                .createDate(dto.getCreateDate() == null ? Instant.now() : dto.getCreateDate())
                .updateBy(dto.getUpdateBy() == null ? uid : dto.getUpdateBy())
                .modifiedDate(dto.getModifiedDate() == null ? Instant.now() : dto.getModifiedDate())
                .status(dto.getStatus() == null ? 1 : dto.getStatus())
                .appraisalVendorSelectionPlanId(dto.getAppraisalVendorSelectionPlanId())
                .content(dto.getContent())
                .isSuitableApprove(dto.getIsSuitableApprove())
                .isSuitableProperty(dto.getIsSuitableProperty())
                .build();
    }


    public static AppraisalPurchasePlanContentDto toDto(Long cid, String uid, AppraisalPurchasePlanContent request) {
        return AppraisalPurchasePlanContentDto.builder()
                .id(request.getId() == null ? null : request.getId())
                .companyId(request.getCompanyId() == null ? cid : request.getCompanyId())
                .createBy(request.getCreateBy() == null ? uid : request.getCreateBy())
                .createDate(request.getCreateDate() == null ? Instant.now() : request.getCreateDate())
                .updateBy(request.getUpdateBy() == null ? uid : request.getUpdateBy())
                .modifiedDate(request.getModifiedDate() == null ? Instant.now() : request.getModifiedDate())
                .status(request.getStatus() == null ? 1 : request.getStatus())
                .appraisalVendorSelectionPlanId(request.getAppraisalVendorSelectionPlanId())
                .content(request.getContent())
                .isSuitableApprove(request.getIsSuitableApprove())
                .isSuitableProperty(request.getIsSuitableProperty())
                .build();
    }
}

