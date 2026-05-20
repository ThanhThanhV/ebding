package com.xdp.model;

import com.xdp.event.AuditTrailListener;
import com.xdp.lib.models.PersistableEntity;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;
import org.hibernate.annotations.UuidGenerator;
import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.SQLRestriction;

import jakarta.persistence.*;
import java.time.Instant;
@EntityListeners(AuditTrailListener.class)
@Entity
@Data
@SuperBuilder
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(callSuper = false)
@Table(name = "tender_notice")
@SQLDelete(sql = "UPDATE {h-schema}tender_notice  SET status = 0 WHERE id=? AND version = ?")
@SQLRestriction("status <> 0")
public class TenderNotice extends ExPersistableEntity<String> {
    @Id

        @GeneratedValue
    @UuidGenerator
    private String id;
    private String code;
    private String type; // loại TBMT/TBYC
    private String typeTenderNotice;
    @Column(columnDefinition = "varchar(255)")
    private String biddingCode;
    @Column(columnDefinition = "text")
    private String biddingName;
    @Column(columnDefinition = "varchar(255)")
    private String typeBidding;
    @Column(columnDefinition = "varchar(50)")
    private String biddingId;
    @Column(columnDefinition = "varchar(50)")
    private String tenderNoticeState;
    //    @Column(columnDefinition = "varchar(4000)")
    private String name; //tên dự án/dự toán mua sắm
    private String typeContract; // loại hợp đồng
    @Column(columnDefinition = "varchar(255)")
    private String timeContract;// thời gian thực hiện hợp đồng
    @Column(columnDefinition = "varchar(255)")
    private String decisionApproved; // Quyết định phê duyệt
    @Column(columnDefinition = "varchar(255)")
    private String authority; // Cấp thẩm quyền
    @Column(columnDefinition = "TIMESTAMP WITH TIME ZONE")
    private Instant releaseDate; // ngày ban hành
    @Column(columnDefinition = "varchar(255)")
    private String startSelectVendorDate; // thời gian tổ chức lựa chọn nhà thầu
    private String selectVendorType; //hình thức lựa chọn nhà thầu
    private String selectVendorMethod; // phương thức lựa chọn nhà thầu
    @Column(columnDefinition = "text")
    private String sourceFund;// Nguồn vốn
    @Column(columnDefinition = "varchar(255)")
    private String releasePrepareBiddingDocumentDate; // thời gian phát hành và chuẩn bị
    @Column(columnDefinition = "TIMESTAMP WITH TIME ZONE")
    private Instant releaseBiddingDocumentDate; // thời gian phát hành
    @Column(columnDefinition = "TIMESTAMP WITH TIME ZONE")
    private Instant closeBiddingDate;
    @Column(columnDefinition = "TIMESTAMP WITH TIME ZONE")
    private Instant openBiddingDate;
    @Column(columnDefinition = "TIMESTAMP WITH TIME ZONE")
    private Instant closeNewBiddingDate;
    @Column(columnDefinition = "TIMESTAMP WITH TIME ZONE")
    private Instant openNewBiddingDate;
    @Column(columnDefinition = "text")
    private String contact;
    private String email;
    private String phone;
    private String fax;
    private Long biddingDocumentFee; // giá bán 1 bộ HSMT/HSYC
    private String biddingDocumentFeeUnit;
    @Column(columnDefinition = "text")
    private String releaseBiddingDocumentLocation; // địa điểm phát hành
    @Column(columnDefinition = "varchar(255)")
    private String bidCoverValue; // giá trị bảo đảm
    private String timeCoverValue; // hiệu lực đảm bảo dự thầu
    @Column(columnDefinition = "text")
    private String noticeForm; // Mẫu thông báo
    @Column(columnDefinition = "text")
    private String noticeTitle; // Tiêu đề
    @Column(columnDefinition = "text")
    private String noticeContent; // nội dung
    private String language; // nội dung
    @Column(columnDefinition = "text")
    private String noticeFillContent; // nội dung sau khi fill
    @Column(columnDefinition = "TIMESTAMP WITH TIME ZONE")
    private Instant postDate;
    private String statusBidding;// mapping tương ứng với trạng thái gói thầu để hiển thị trên portal
    private String deskPhone; // điện thoại
    @Column(columnDefinition = "TIMESTAMP WITH TIME ZONE")
    private Instant postDateTBMT; // điện thoại
}
