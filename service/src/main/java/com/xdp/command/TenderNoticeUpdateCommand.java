package com.xdp.command;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.log4j.Log4j2;

import java.io.Serializable;
import java.util.Date;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Log4j2
public class TenderNoticeUpdateCommand implements Serializable {
    private String biddingCode;
    private String biddingName;
    private String typeBidding;
    private String biddingStatus;
    private String name; //tên dự án/dự toán mua sắm
    private Date releaseBiddingDocumentDate; // thời gian phát hành
    private Date closeBiddingDate;
    private Date openBiddingDate;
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
}
