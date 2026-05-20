package com.xdp.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Slf4j
public class EstimateAppraisalDto {
    private String id;
    private String prNumber;
    private String divisionRefNo;
    private String prName;
    private Instant requestDate;
    private String costEstimateRefNo;
    private Instant approvedDate;
    private String state;
    private String estimateReleaseUnit;
    private String budgetingAndAppraisalProcess;
    private String estimator;
    private Instant validFrom;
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
    private Instant decisionPublishDate;
    private Integer status;
    private String createBy;
    private Instant createDate;
    private String updateBy;
    private Instant modifiedDate;
    private Long version;
    private String reportNumber; // số báo cáo/biên bản

}
