package com.xdp.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.log4j.Log4j2;


public interface PortalTenderNoticeDtoInterface {
    String getId();
    String getCode();
    String getBiddingCode();
    String getBiddingName();
    String getName();
    String getTypeContract();
    String getState();
    String getReleasePrepareBiddingDocumentDate();
    String getReleaseBiddingDocumentDate();
    String getCloseBiddingDate();
    String getNewCloseBiddingDate();
    String getOpenBiddingDate();
    String getUserId();
    String getTenderStatus();
}
