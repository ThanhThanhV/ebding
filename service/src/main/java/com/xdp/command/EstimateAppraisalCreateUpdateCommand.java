package com.xdp.command;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;
import lombok.extern.log4j.Log4j2;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.util.Date;

@Data
@SuperBuilder
@AllArgsConstructor
@NoArgsConstructor
@Log4j2
public class EstimateAppraisalCreateUpdateCommand implements Serializable {
    private String prNumber;
    private String divisionRefNo;
    private String prName;
    private Date requestDate;
    private String costEstimateRefNo;
    private Date approvedDate;
    private String state;
    private String estimateReleaseUnit;
    @NotBlank
    private String budgetingAndAppraisalProcess;
    private String estimator;
    @NotNull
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
}
