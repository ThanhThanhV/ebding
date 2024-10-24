package com.xdp.model;

import com.xdp.dto.AppraisalPurchasePlanContentDto;
import com.xdp.dto.AppraisalPurchasePlanDecisionDto;
import com.xdp.event.AuditTrailListener;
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
@Table(name = "appraisal_purchase_plan_content")
//@SQLDelete(sql = "UPDATE {h-schema}appraisal_purchase_plan_content SET status = 0 WHERE id=? AND version = ?")
@Where(clause="status <> 0")
public class AppraisalPurchasePlanContent extends ExPersistableEntity<Long> {
    @Id
    @GenericGenerator(name = "id", strategy = "com.xdp.lib.generator.SnowflakeId")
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
                .createDate(dto.getCreateDate() == null ? new Date() : dto.getCreateDate())
                .updateBy(dto.getUpdateBy() == null ? uid : dto.getUpdateBy())
                .modifiedDate(dto.getModifiedDate() == null ? new Date() : dto.getModifiedDate())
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
                .createDate(request.getCreateDate() == null ? new Date() : request.getCreateDate())
                .updateBy(request.getUpdateBy() == null ? uid : request.getUpdateBy())
                .modifiedDate(request.getModifiedDate() == null ? new Date() : request.getModifiedDate())
                .status(request.getStatus() == null ? 1 : request.getStatus())
                .appraisalVendorSelectionPlanId(request.getAppraisalVendorSelectionPlanId())
                .content(request.getContent())
                .isSuitableApprove(request.getIsSuitableApprove())
                .isSuitableProperty(request.getIsSuitableProperty())
                .build();
    }
}

