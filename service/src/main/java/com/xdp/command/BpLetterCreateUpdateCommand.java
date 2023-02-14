package com.xdp.command;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.log4j.Log4j2;

import javax.validation.constraints.NotBlank;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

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
    private BigDecimal bidCoverValue;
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
}
