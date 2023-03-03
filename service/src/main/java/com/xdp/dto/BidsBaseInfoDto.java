package com.xdp.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.log4j.Log4j2;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Log4j2
public class BidsBaseInfoDto {
    private String id;
    private String bidsOpenReportId;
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
