package com.xdp.dto;

import com.xdp.model.AppraisalContentDetail;
import com.xdp.model.AppraisalPurchasePlanContent;
import jakarta.persistence.Column;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.log4j.Log4j2;

import java.util.Date;
import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Log4j2
public class AppraisalDto {
    private Long id;
    private Long companyId;
    private String createBy;
    private Date createDate;
    private String updateBy;
    private Date modifiedDate;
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
