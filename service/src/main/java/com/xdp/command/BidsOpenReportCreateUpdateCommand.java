package com.xdp.command;

import com.xdp.dto.VendorSubmissionDto;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import jakarta.validation.constraints.NotBlank;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Slf4j
public class BidsOpenReportCreateUpdateCommand implements Serializable {
    @NotBlank
    private String biddingPackageCode;
    @NotBlank
    private String biddingPackageName;
    private String biddingType;
    private String openAddress;
    private String openMethod;
    private Instant closeTime;
    private Instant openTime;
    private Instant receiveTime;
    private Instant openCompleteTime;
    private String type;
    private String state;
    private String currencyCode;
    private String decisionRefNo;
    private Instant approvedDate;
    private String authorizationLevel;
    private List<BidsVendorCreateCommand> bidsVendors;
    private List<BidsBaseInfoCreateUpdateCommand> bidsBaseInfos;
    private List<ReOfferVendors> reOfferVendors;
    private List<OfficeRepresentative> officeRepresentatives;
    private String reOffer;
//    danh sách nhà thầu nộp hồ sơ dự thầu
    private List<VendorSubmissionDto> vendorSubmissions;
    private String reportNumber;

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    @Slf4j
    public static class BidsVendorCreateCommand implements Serializable {
        private String vendorCode;
        private String formalName;
        private String taxIdentificationNumber;
        private String representative;
        private String position;
    }

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    @Slf4j
    public static class BidsBaseInfoCreateUpdateCommand implements Serializable {
        private String vendorCode;
        private String formalName;
        private String shortName;
        private String bidsOriginCopyNumber;
        private String effectiveBids;
        private String bidGuarantee;
        private String durationOfContract;
        private BigDecimal bidAmount;
        private BigDecimal discountAmount;
        private BigDecimal actualAmount;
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
        private String partCode;
        private String note;
    }

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    @Slf4j
    public static class ReOfferVendors implements Serializable {
        private String id;
        private String biddingPackageCode;
        private String code;
        private String formalName;
        private String taxIdentificationNumber;
        private String representative;
        private String email;
        private String phoneNumber;
        private String state;
        private String userId;

        private String policyDeployId;
        private Instant submitDate;
        private String submitMethod;
        private String pushLetterState;
        private Instant boughtDate;

        private String createSource;
        private String evaluationState;

        private String situation;
        private String situationState;
        private List<String> partCodes;
        private Integer hasFeedBack;
        private String groupVersion;
    }

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    @Slf4j
    public static class OfficeRepresentative implements Serializable {
        private String name;
        private String position;
    }
}
