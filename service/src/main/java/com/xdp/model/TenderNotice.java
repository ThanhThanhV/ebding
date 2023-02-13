package com.xdp.model;

import com.xdp.lib.models.PersistableEntity;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;
import org.hibernate.annotations.GenericGenerator;

import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.Id;
import javax.persistence.Table;
import java.util.Date;

@Entity
@Data
@SuperBuilder
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(callSuper = false)
@Table(name = "tender_notice")
public class TenderNotice extends PersistableEntity<String> {
    @Id
    @GeneratedValue(generator = "uuid")
    @GenericGenerator(name = "uuid", strategy = "uuid")
    private String id;
    private String code;
    private String biddingId;
    private String biddingName;
    private String typeBidding;
    private String name; //tên dự án/dự toán mua sắm
    private String typeContract; // loại hợp đồng
    private String timeContract;// thời gian thực hiện hợp đồng
    private String decisionApproved; // Quyết định phê duyệt
    private String authority; // Cấp thẩm quyền
    private Date releaseDate; // ngày ban hành
    private Date startSelectVendorDate; // thời gian tổ chức lựa chọn nhà thầu
    private String selectVendorType; //hình thức lựa chọn nhà thầu
    private String selectVendorMethod; // phương thức lựa chọn nhà thầu
    private String sourceFund;// Nguồn vốn
    private String releasePrepareBiddingDocumentDate; // thời gian phát hành và chuẩn bị
    private Date releaseBiddingDocumentDate; // thời gian phát hành
    private Date closeBiddingDate;
    private Date openBiddingDate;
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
}
