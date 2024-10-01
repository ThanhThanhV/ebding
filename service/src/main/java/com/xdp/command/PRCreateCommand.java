package com.xdp.command;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.log4j.Log4j2;

import jakarta.validation.constraints.NotNull;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Log4j2
public class PRCreateCommand implements Serializable {
    //    so don hang
    private String divisionRefNo;
    //    ma don hang
    @NotNull(message = "pr_number_not_null")
    private String prNumber;
    private String name;
    private Date requestDate;
    private String prType;
    private String priority;
    private String requesterUnit;
    private String requester;
    private String actor;
    private String buyer;
    private String state;
    private BigDecimal durationOfContract;
    private Date approvedDate;
    private String financialSources;
    private String purpose;
    private String baseProposition;
    private String necessaryDocument;
    //    cost estimate information
    private BigDecimal estimatedAmount;
    private Date estimatedApplyPlan;
    private BigDecimal estimatedReleasedNumber;
    private String estimator;
    private String costEstStatus;
    private Date costEstRequestReceiving;
    private Date costEstRequestCompleting;
    private Date costEstUpdate;
    //    exchange rate information
    private BigDecimal exchangeRate;
    private Date exchangeRateDate;
    private String remark;
    //    tax information
    private BigDecimal totalBaseAmount;
    private BigDecimal preTaxTotal;
    private String logisticTaxCode;
    private BigDecimal taxPercentage;
    private BigDecimal taxTotal;
    private BigDecimal generalTaxAmount;
    private BigDecimal logisticCostAmount;
    private String contractType;
    private String costEstimateRefNo;
    private Date costEstimateSigning;
    private Date executedDatePC;
    private String currencyCode;
    private String status;
    private String departmentLeader;
    //update
    private String biddingPackageId;
    private String biddingPackageCode;
    private String biddingPackageName;
    private String purchaseRequisitionCreateUserId;
    private Date purchaseRequisitionCreateDate;
}
