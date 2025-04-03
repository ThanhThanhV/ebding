package com.xdp.command;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.log4j.Log4j2;

import jakarta.persistence.Column;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Log4j2
public class BpApprovalCreateUpdateCommand implements Serializable {
    @NotNull
    private String biddingPackageCode;
    @NotNull
    private String biddingPackageName;
    private BigDecimal totalAmount;
    private String vendorSelectionMethod;
    private String biddingType;
    private Integer partNumber;
    private String fundResource;
    private List<BigDecimal> partialEstimateAmount;
    private String title;
    private List<DecisionCommand> legalBase;
    private String additionalGrounds;
    private String evaluationTime;
    private String authorLevel;

    private String projectName;
    private String position;
    private String phase;
    private String productFormed;
    private String itemConstruction;
    private String contractCode;
    private String itemHHDV;
    private String itemExplanation;
    private String procurementMethod;
    private String itemHdType;
    private String contractNumber;
    private String executionTime;
    private String startDate;
    private String endDate;
    private String totalValue;
    private String paymentTerms;

    @NotBlank
    private String type;
    private List<BpApprovalProposeCommand> proposes;
    private List<BpVendorReportCommand> vendorReports;

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    @Log4j2
    public static class BpApprovalProposeCommand implements Serializable {
        private String vendorCode;
        private String vendorName;
        private String contractType;
//        gia tri hop dong
        private BigDecimal generalTotalAmount;
        private String generalTotalAmountInWord;
        private String partCode;
        private Boolean changeEstimate;
        private String financeResource;
        private String remark;
        private String warrantyTime;
        private String estimateRemark;
        private String executionTime;
    }
}
