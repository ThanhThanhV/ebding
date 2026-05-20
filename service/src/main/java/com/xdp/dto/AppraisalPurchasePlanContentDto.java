package com.xdp.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import lombok.extern.slf4j.Slf4j;

import java.time.Instant;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Slf4j
public class AppraisalPurchasePlanContentDto {
    private Long id;
    private Long companyId;
    private String createBy;
    private Instant createDate;
    private String updateBy;
    private Instant modifiedDate;
    private Integer status;
    private Long appraisalVendorSelectionPlanId;
    private String content;
    private Boolean isSuitableApprove;
    private Boolean isSuitableProperty;
}
