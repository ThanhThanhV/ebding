package com.xdp.dto;


import java.math.BigDecimal;
import java.util.Date;

public interface BpBdInterface {
    String getBiddingPackageId();

    String getBiddingPackageCode();

    String getBiddingPackageName();

    Date getClosedBiddingDate();


    Date getOpenedBiddingDate();

    BigDecimal getBidCoverValue();

    String getBidCoverUnit();


    Long getEffectiveBiddingDocumentTime();

    String getEffectiveBiddingDocumentUnit();

    Long getBidEffectiveCoverTime();

    String getBidEffectiveCoverUnit();

    String getCurrencyCode();

    String getBuyerUnit();

    String getBiddingPackageState();

    String getTypeDocument();

    String getBiddingDocumentState();
}
