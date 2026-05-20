package com.xdp.command;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import jakarta.validation.constraints.NotNull;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.Instant;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Slf4j
public class PRCreateCommand implements Serializable {
    //    so don hang
    private String divisionRefNo;
    //    ma don hang
    @NotNull(message = "pr_number_not_null")
    private String prNumber;
    private String name;
    private Instant requestDate;
    private String prType;
    private String priority;
    private String requesterUnit;
    private String requester;
    private String actor;
    private String buyer;
    private String state;
    private BigDecimal durationOfContract;
    private Instant approvedDate;
    private String financialSources;
    private String purpose;
    private String baseProposition;
    private String necessaryDocument;
    //    cost estimate information
    private BigDecimal estimatedAmount;
    private Instant estimatedApplyPlan;
    private BigDecimal estimatedReleasedNumber;
    private String estimator;
    private String costEstStatus;
    private Instant costEstRequestReceiving;
    private Instant costEstRequestCompleting;
    private Instant costEstUpdate;
    //    exchange rate information
    private BigDecimal exchangeRate;
    private Instant exchangeRateDate;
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
    private Instant costEstimateSigning;
    private Instant executedDatePC;
    private String currencyCode;
    private String status;
    private String departmentLeader;
    //update
    private String biddingPackageId;
    private String biddingPackageCode;
    private String biddingPackageName;
    private String purchaseRequisitionCreateUserId;
    private Instant purchaseRequisitionCreateDate;
}
