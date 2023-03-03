package com.xdp.command;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.log4j.Log4j2;

import javax.validation.constraints.NotBlank;
import java.io.Serializable;
import java.util.Date;
import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Log4j2
public class BidsOpenReportCreateUpdateCommand implements Serializable {
    @NotBlank
    private String biddingPackageCode;
    @NotBlank
    private String biddingPackageName;
    private String biddingType;
    private String openAddress;
    private String openMethod;
    private Date closeTime;
    private Date openTime;
    private Date receiveTime;
    private Date openCompleteTime;
    private String type;
    private String state;
    private String currencyCode;
    private String decisionRefNo;
    private Date approvedDate;
    private String authorizationLevel;
    private List<BidsVendorCreateCommand> bidsVendors;
    private List<BidsBaseInfoCreateUpdateCommand> bidsBaseInfos;

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    @Log4j2
    public static class BidsVendorCreateCommand implements Serializable {
        private String vendorCode;
        private String vendorShortName;
        private String formalName;
        private String taxIdentificationNumber;
        private String representative;
        private String position;
    }

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    @Log4j2
    public static class BidsBaseInfoCreateUpdateCommand implements Serializable {
        private String vendorCode;
        private String vendorShortName;
        private String formalName;
        private String bidsOriginCopyNumber;
        private String effectiveBids;
        private String bidGuarantee;
        private String durationOfContract;
        private String bidAmount;
        private String discountAmount;
        private String actualAmount;
        private String remark;
        private String requestWithdrawalBids;
        private String sealingStatusBids;
        private String originalInfo;
        private String copyNumber;
        private String validityPeriodProposal;
        private String tenderGuaranteeInfo;
        private String contractExecutionTime;
        private String sealStatusFp;
        private String qualifiedTechnicalScore;
        private String bidFormUnderFp;
        private String extensionLetter;
    }
}
