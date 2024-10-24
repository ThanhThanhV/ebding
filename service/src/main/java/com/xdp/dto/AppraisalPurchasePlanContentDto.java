package com.xdp.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.log4j.Log4j2;

import java.util.Date;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Log4j2
public class AppraisalPurchasePlanContentDto {
    private Long id;
    private Long companyId;
    private String createBy;
    private Date createDate;
    private String updateBy;
    private Date modifiedDate;
    private Integer status;
    private Long appraisalVendorSelectionPlanId;
    private String content;
    private Boolean isSuitableApprove;
    private Boolean isSuitableProperty;
}
