package com.xdp.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.jpa.repository.Query;

import java.math.BigDecimal;
import java.time.Instant;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Slf4j
public class PurchaseRequisitionDto {
    private String id;
    private Long companyId;
    private String divisionRefNo;
    private String prNumber;
    private String name;
    private Instant requestDate;
    private String prType;
    private Integer procurementType;
    private String priority;
    private String requesterUnit;
    private String requesterUnitName;
    private String requesterEmail;
    private String requester;
    private String requesterName;
    private String estimator;
    private String estimatorName;
    private String estimatorEmail;
    private String actor;
    private String buyer;
    private String buyerName;
    private String buyerUnitName;
    private String state;
    private String usageState; // OPEN/CLOSED lấy từ ProcurementRequest
    private Integer durationOfContract;
    private Instant approvedDate;
    private String financialSources;
    private String purpose;
    private String baseProposition;
    private String necessaryDocument;
    //    cost estimate information
    private BigDecimal estimatedAmount;
    private Instant  estimatedApplyPlan;
    private Integer estimatedReleasedNumber;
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
    private Integer taxPercentage;
    private BigDecimal taxTotal;
    private BigDecimal generalTaxAmount;
    private BigDecimal logisticCostAmount;
    private String contractType;
    private String processState;
    private String generalComment;
    private String costEstimateRefNo;
    private Instant costEstimateSigning;
    private String currencyCode;
    private String costEstimateProcessing;
    private Integer status;
    private String createBy;
    private Instant createDate;
    private String updateBy;
    private Instant modifiedDate;
    private Instant executedDatePC;
    private Long version;
    private String fundCode;

    private Instant purchaseRequisitionCreateDate;
    private String purchaseRequisitionCreateUserId;
    private String biddingPackageId;
    private String biddingPackageName;
    private String biddingPackageCode;

    public PurchaseRequisitionDto(String id, Instant purchaseRequisitionCreateDate, String purchaseRequisitionUserCreateId, Integer status, String state, String biddingPackageId, String biddingPackageCode, String biddingPackageName, String processState) {
        this.id = id;
        this.purchaseRequisitionCreateDate = purchaseRequisitionCreateDate;
        this.purchaseRequisitionCreateUserId = purchaseRequisitionUserCreateId;
        this.state = state;
        this.status = status;
        this.biddingPackageId = biddingPackageId;
        this.biddingPackageCode = biddingPackageCode;
        this.biddingPackageName = biddingPackageName;
        this.processState = processState;
    }

}
