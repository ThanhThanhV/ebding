package com.xdp.dto;

import java.util.Date;

public interface PortalBiddingPackageInterface {
    String getReleasePrepareBiddingDocumentDate(); // thời gian phát hành và chuẩn bị
    Date getCloseBiddingDate(); // thời gian phát hành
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
}
