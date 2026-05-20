package com.xdp.command;

import com.xdp.dto.VendorDto;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import jakarta.validation.constraints.NotBlank;
import lombok.extern.slf4j.Slf4j;

import java.io.Serializable;
import java.time.Instant;
import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Slf4j
public class BpLetterCreateUpdateCommand implements Serializable {
    @NotBlank
    private String description;
    @NotBlank
    private String biddingPackageCode;
    @NotBlank
    private String biddingPackageName;
    private Instant closedBiddingDate;
    private Instant newCloseBiddingDate;
    private Instant openedBiddingDate;
    private Instant newOpenedBiddingDate;
    private String bidCoverValue;
    private String bidCoverUnit;
    private String recipient;
    private Long effectiveBiddingDocumentTime;
    private String effectiveBiddingDocumentUnit;
    private Long newEffectiveBiddingDocumentTime;
    private String newEffectiveBiddingDocumentUnit;
    private Long bidEffectiveCoverTime;
    private String bidEffectiveCoverUnit;
    private Long newBidEffectiveCoverTime;
    private String newBidEffectiveCoverUnit;
    private String currencyCode;
    private String buyerUnit;
    private String remark;
    @NotBlank
    private String type;
    private String deliveryRequirement;
    private String addressRequirement;
    private String deadlinePaymentRequirement;
    private String rfqRemark;
    private Instant deadlineRfqReply;
    private Integer effectiveRfqTime;
    private Instant passwordSupplyTime;
    private String contractType;
    private String receiveLocation;
    private String contact;
    private Instant portalOnPublishDate;
    private String extensionReason;
    private String report;
    private String biddingType;
    private String divisionRefNos;
    private String prNumbers;
    private String noteLeader;
    private String noteDeputyManager;
    private String authorLevel;
    private String noteBaseAndAdditional;
    private Instant biddingDocumentPublish;
    //    id cua bidding package vendor
    private List<String> biddingPackageVendorIds;
    private List<BiddingPackageLetterDecisionCommand> decisions;
    private String reportNumber; // số báo cáo/biên bản

    private String submitApplicationMethod; //hinh thuc nop ho so TD
    private List<VendorDto> vendorDtos; // số báo cáo/biên bản
}
