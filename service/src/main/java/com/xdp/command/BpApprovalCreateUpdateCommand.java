package com.xdp.command;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.xdp.model.BiddingPackageApprovalItem;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.log4j.Log4j2;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;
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

    private String prCode;
    private String contractCode;
    private String itemHHDV;
    private String itemExplanation;
    private String itemHdType;
    private String contractNumber;
    private String executionTime;
    private String reason;
    private String vendorId;
    private String currencyId;
    private BigDecimal totalValueBeforeTax;
    private BigDecimal taxAmount;
    private BigDecimal totalValueAfterTax;
    private String paymentTerms;

    @JsonFormat(pattern = "yyyy-MM-dd")
    private Date startDate;
    @JsonFormat(pattern = "yyyy-MM-dd")
    private Date endDate;

    @NotBlank
    private String type;
    private List<BpApprovalProposeCommand> proposes;
    private List<BpVendorReportCommand> vendorReports;
    private List<BiddingPackageApprovalItem> items;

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
