package com.xdp.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.log4j.Log4j2;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Log4j2
public class EstimateAppraisalDto {
    private String id;
    private String prNumber;
    private String divisionRefNo;
    private String prName;
    private Date requestDate;
    private String costEstimateRefNo;
    private Date approvedDate;
    private String state;
    private String estimateReleaseUnit;
    private String budgetingAndAppraisalProcess;
    private String estimator;
    private Date validFrom;
    private String legalBasisAppreciate;
    private String remark;
    private String estimateReleaseAppreciate;
    private String inappropriateContent;
    private String estimateContentAppreciate;
    private String unresponsiveContent;
    private String estimateDeterminingMethod;
    private String approvedCapitalValue;
    private String estimatedValueAfterAppraisal;
    private String differentialFee;
    private String evaluationResult;
    private BigDecimal totalBaseAmount;
    private List<EaDecisionDto> decisions;
    private String comment;
    private String decisionNo;
    private String authorLevel;
    private Date decisionPublishDate;
    private Integer status;
    private String createBy;
    private Date createDate;
    private String updateBy;
    private Date modifiedDate;
    private Long version;
    private String reportNumber; // số báo cáo/biên bản

}
