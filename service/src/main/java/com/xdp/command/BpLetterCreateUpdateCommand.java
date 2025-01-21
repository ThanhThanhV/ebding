package com.xdp.command;

import com.xdp.dto.VendorDto;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.log4j.Log4j2;

import jakarta.validation.constraints.NotBlank;
import java.io.Serializable;
import java.util.Date;
import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Log4j2
public class BpLetterCreateUpdateCommand implements Serializable {
    @NotBlank
    private String description;
    @NotBlank
    private String biddingPackageCode;
    @NotBlank
    private String biddingPackageName;
    private Date closedBiddingDate;
    private Date newCloseBiddingDate;
    private Date openedBiddingDate;
    private Date newOpenedBiddingDate;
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
    private Date deadlineRfqReply;
    private Integer effectiveRfqTime;
    private Date passwordSupplyTime;
    private String contractType;
    private String receiveLocation;
    private String contact;
    private Date portalOnPublishDate;
    private String extensionReason;
    private String report;
    private String biddingType;
    private String divisionRefNos;
    private String prNumbers;
    private String noteLeader;
    private String noteDeputyManager;
    private String authorLevel;
    private String noteBaseAndAdditional;
    private Date biddingDocumentPublish;
    //    id cua bidding package vendor
    private List<String> biddingPackageVendorIds;
    private List<BiddingPackageLetterDecisionCommand> decisions;
    private String reportNumber; // số báo cáo/biên bản

    private String submitApplicationMethod; //hinh thuc nop ho so TD
    private List<VendorDto> vendorDtos; // số báo cáo/biên bản
}
