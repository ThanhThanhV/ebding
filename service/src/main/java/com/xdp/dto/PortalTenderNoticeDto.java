package com.xdp.dto;

import com.xdp.model.BiddingPackageItem;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.log4j.Log4j2;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Log4j2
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
    private String userId;
    private String tenderStatus;
    private Date documentReleaseDate; // Thời điểm phát hành HSMT (2)
    private Date bidClosingTime; // Thời điểm đóng thầu (19)
    private Date bidOpeningTime; // Thời điểm mở thầu (20)
}
