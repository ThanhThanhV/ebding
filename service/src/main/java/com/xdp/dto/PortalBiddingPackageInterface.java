package com.xdp.dto;

import java.time.Instant;

public interface PortalBiddingPackageInterface {
    String getReleaseBiddingDocumentDate();
    String getBiddingDocumentReleaseDate();
    Instant getCloseBiddingDate(); // thời gian phát hành
    Instant getCloseNewBiddingDate();
    Instant getCloseTime(); // thời gian phát hành
    Instant getNewCloseTime(); // thời gian phát hành
    String getBiddingPackageCode();
    String getBiddingPackageName();
    String getBiddingPackageVendorCode();
    String getFormalName();
    String getTaxIdentificationNumber();
    String getRepresentative();
    String getPhoneNumber();
    String getBiddingPackageVendorState();
    String getUserId();
    String getTenderNoticeId();
    String getBiddingPackageId();
    String getEmail();
    Long getBiddingDocumentFee();
    String getVendorSelectionMethod();
    String getBiddingDocumentFeeUnit();
    String getCurrencyCode();
    String getBiddingPackageState();
    String getBuyerEmail();

    // for situation
    String getSituation();
    String getSituationState();
    String getPartCodes();
    String getGroupVersion();
    String getBuyerFullName();
    String getBiddingType();
    String getShortName();

    String getType();

}
