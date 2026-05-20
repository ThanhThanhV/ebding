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
public class TenderNoticeCreateCommand implements Serializable {
    private String biddingCode;
    private String biddingName;
    private String typeBidding;
    private String type; // loại TBMT/TBYC
    private String name; //tên dự án/dự toán mua sắm
    private String typeContract; // loại hợp đồng
    private String timeContract;// thời gian thực hiện hợp đồng
    private String decisionApproved; // Quyết định phê duyệt
    private String authority; // Cấp thẩm quyền
    private Instant releaseDate; // ngày ban hành
    private String startSelectVendorDate; // thời gian tổ chức lựa chọn nhà thầu
    private String selectVendorType; //hình thức lựa chọn nhà thầu
    private String selectVendorMethod; // phương thức lựa chọn nhà thầu
    private String sourceFund;// Nguồn vốn
    private String releasePrepareBiddingDocumentDate; // thời gian phát hành và chuẩn bị
    private Instant releaseBiddingDocumentDate; // thời gian phát hành
    private Instant closeBiddingDate;
    private Instant openBiddingDate;
    private Instant closeNewBiddingDate;
    private Instant openNewBiddingDate;
    private String contact;
    private String email;
    private String phone;
    private String fax;
    private Long biddingDocumentFee; // giá bán 1 bộ HSMT/HSYC
    private String biddingDocumentFeeUnit;
    private String releaseBiddingDocumentLocation; // địa điểm phát hành
    private String bidCoverValue; // giá trị bảo đảm
    private String timeCoverValue; // hiệu lực đảm bảo dự thầu
    private String noticeForm; // Mẫu thông báo
    private String noticeTitle; // Tiêu đề
    private String noticeContent; // nội dung
    private String language;
    private String deskPhone;
    private Instant postDateTBMT;
}
