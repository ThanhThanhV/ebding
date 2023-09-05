package com.xdp.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.log4j.Log4j2;

import java.util.Date;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Log4j2
public class TenderNoticeListDto {
    private String id;
    private String code;
    private String type; // loại TBMT/TBYC
    private String biddingCode;
    private String biddingName;
    private String typeBidding;
    private String name; //tên dự án/dự toán mua sắm
    private String typeContract; // loại hợp đồng
    private String timeContract;// thời gian thực hiện hợp đồng
    private String decisionApproved; // Quyết định phê duyệt
    private String authority; // Cấp thẩm quyền
    private Date releaseDate; // ngày ban hành
    private String startSelectVendorDate; // thời gian tổ chức lựa chọn nhà thầu
    private String selectVendorType; //hình thức lựa chọn nhà thầu
    private String selectVendorMethod; // phương thức lựa chọn nhà thầu
    private String sourceFund;// Nguồn vốn
    private String releasePrepareBiddingDocumentDate; // thời gian phát hành và chuẩn bị
    private Date releaseBiddingDocumentDate; // thời gian phát hành
    private Date closeBiddingDate;
    private Date openBiddingDate;
    private String contact;
    private String nameUser;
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
    private String noticeFillContent; // nội dung sau khi fill
    private Date postDate;
    private Date postDateTBMT;
    private String createBy;
    private Date createDate;
    private Boolean care;
    private Integer status;
    private String statusBidding; // mapping tương ứng với trạng thái gói thầu để hiển thị trên portal
    private String state; // trạng thái gói thầu
    private String typeTenderNotice; // get list liên quan đến
    private Date closeNewBiddingDate;
    private Date openNewBiddingDate;
    private String deskPhone;
}
