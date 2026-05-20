package com.xdp.command;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import lombok.extern.slf4j.Slf4j;

import java.io.Serializable;
import java.time.Instant;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Slf4j
public class TenderNoticeUpdateCommand implements Serializable {
    private String biddingCode;
    private String biddingName;
    private String type;
    private String name; //tên dự án/dự toán mua sắm
    private Instant releaseBiddingDocumentDate; // thời gian phát hành
    private Instant closeBiddingDate;
    private Instant openBiddingDate;
    private String contact;
    private String email;
    private String phone;
    private String fax;
    private Long biddingDocumentFee; // giá bán 1 bộ HSMT/HSYC
    private String biddingDocumentFeeUnit;
    private String releaseBiddingDocumentLocation;
    private String noticeForm;
    private String noticeTitle;
    private String noticeContent;
    private String noticeFillContent;
    private String language;
    private String deskPhone;
}
