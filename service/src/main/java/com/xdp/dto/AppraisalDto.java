package com.xdp.dto;

import com.xdp.model.AppraisalContentDetail;
import com.xdp.model.AppraisalPurchasePlanContent;
import jakarta.persistence.Column;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import lombok.extern.slf4j.Slf4j;

import java.time.Instant;
import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Slf4j
public class AppraisalDto {
    private Long id;
    private Long companyId;
    private String createBy;
    private Instant createDate;
    private String updateBy;
    private Instant modifiedDate;
    private Integer status;
    private String code;
    private String name;
    private Long vendorSelectionPlanId;
    private Boolean isWorkScope;
    private Boolean isCostEstimate;
    private Boolean isFundingSource;
    private Boolean isDepartmentProcurement;
    private String otherContent;
    private String description;

    private List<AppraisalPurchasePlanContentDto> contents;
    private List<AppraisalPurchasePlanDecisionDto> decisions;
    private String authorizationLevel;

    private String state;
    private String avspState;
    private Long processInstanceId;
}
