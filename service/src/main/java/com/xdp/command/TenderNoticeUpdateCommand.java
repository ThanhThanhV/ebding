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
    private String biddingId;
    private String biddingName;
    private String typeBidding;
    private String name; //tên dự án/dự toán mua sắm
    private Date releaseBiddingDocumentDate; // thời gian phát hành
    private Date closeBiddingDate;
    private Date openBiddingDate;
    private String contact;
    private String email;
    private String phone;
    private String fax;
    private String BiddingDocumentFee; // giá bán 1 bộ HSMT/HSYC
    private Long BiddingDocumentFeeUnit;
    private String releaseBiddingDocumentLocation;
    private String bidCoverValue;
    private String timeCoverValue;
    private String noticeForm;
    private String noticeTitle;
    private String noticeContent;
}
