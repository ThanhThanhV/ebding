package com.xdp.command;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;
import lombok.extern.slf4j.Slf4j;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

@Data
@SuperBuilder
@AllArgsConstructor
@NoArgsConstructor
@Slf4j
public class EaCreateUpdateCommand implements Serializable {
    @NotBlank
    private String prNumber;
    private String divisionRefNo;
    private String prName;
    private String requestDate;
    private String costEstimateRefNo;
    private String approvedDate;
    private String state;
    private String estimateReleaseUnit;
    @NotBlank
    private String budgetingAndAppraisalProcess;
    private String estimator;
    @NotNull
    private String validFrom;
    private String legalBasisAppreciate;
    private String comment;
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
    private String costEstimateProcessing;
    private String remark;
    private String decisionNo;
    private String authorLevel;
    private Instant decisionPublishDate;
    private String reportNumber;

    private List<EaDecisionCreateCommand> decisions;

    @Data
    @SuperBuilder
    @AllArgsConstructor
    @NoArgsConstructor
    @Slf4j
    public static class EaDecisionCreateCommand implements Serializable{
        private String number;
        private String effectDate;
        private String releaseDate;
        private String description;
        private String releaseOffice;
        private String decisionId;
    }
}
