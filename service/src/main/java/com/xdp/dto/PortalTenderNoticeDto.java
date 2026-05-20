package com.xdp.dto;

import com.xdp.model.BiddingPackageItem;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import lombok.extern.slf4j.Slf4j;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Slf4j
public class PortalTenderNoticeDto {
    private String id;
    private String code;
    private String biddingCode;
    private String biddingName;
    private String name;
    private String typeContract;
    private String state;
    private String releasePrepareBiddingDocumentDate;
    private String releaseBiddingDocumentDate;
    private String closeBiddingDate;
    private String newCloseBiddingDate;
    private String openBiddingDate;
    private Instant userId;
    private String tenderStatus;
    private Instant documentReleaseDate; // Thời điểm phát hành HSMT (2)
    private Instant bidClosingTime; // Thời điểm đóng thầu (19)
    private Instant bidOpeningTime; // Thời điểm mở thầu (20)
}
