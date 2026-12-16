package com.xdp.model;

import com.xdp.event.AuditTrailListener;
import com.xdp.event.ChangeBidStateListener;
import com.xdp.lib.annotation.IdSnowflake;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;
import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.SQLRestriction;

import java.math.BigDecimal;
import java.time.Instant;
@EntityListeners({AuditTrailListener.class, ChangeBidStateListener.class})
@Entity
@Data
@SuperBuilder
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(callSuper = false)
@Table(name = "bidding_document")
@SQLDelete(sql = "UPDATE {h-schema}bidding_document SET status = 0 WHERE id=? AND version = ?")
@SQLRestriction("status <> 0")
/**
 * Hồ sơ mua sắm
 *
 * [1] Hồ sơ mua sắm (BiddingDocument) có [1] bộ tiêu chí đánh giá (EvaluationFormV2)
 * */
public class BiddingDocument extends ExPersistableEntity<Long>{
    @Id
    @IdSnowflake
    @GeneratedValue(generator = "id")

    private Long id;
    // Thông tin yêu cầu của gói thầu
    @Column(unique = true)
    private String code;
    private String biddingDocumentName; // Tên gói thầu
    @Column(unique = true, nullable = false)
    private String biddingId;
    @Column(unique = true, nullable = false)
    private String biddingCode;
    private String type; // loại HSMT, HSYC
    private Boolean conductSurvey; // Tổ chức khảo sát hiện trường (15)
    @Column(columnDefinition = "TIMESTAMP WITH TIME ZONE")
    private Instant documentReleaseDate; // Thời điểm phát hành HSMT (2)
    @Column(columnDefinition = "TIMESTAMP WITH TIME ZONE")
    private Instant bidClosingTime; // Thời điểm đóng thầu (19)
    @Column(columnDefinition = "TIMESTAMP WITH TIME ZONE")
    private Instant bidOpeningTime; // Thời điểm mở thầu (20)
    private BigDecimal bidSecurityAmount; // Giá trị bảo lãnh dự thầu (17)
    private BigDecimal packageValue; // Giá trị gói thầu: tổng thành tiền (làm tròn) các dòng hàng của gói, FE tính khi lưu như "Giá trị dự toán" KHLCNT
    private Integer bidSecurityValidity; // Thời hạn hiệu lực của bảo lãnh
    private String biddingType; // Hình thức LCNT
    private String biddingMethod; // Phương thức LCNT

    // Thông tin yêu cầu của hợp đồng mua sắm
    private String contractType; // Hình thức hợp đồng (8)
    private Integer contractValidity; // Thời gian hiệu lực của hợp đồng
    private String contractValidityUnit; //  Thời gian hiệu lực của hợp đồng
    private String deliveryLocation; // Địa điểm giao hàng
    @Column(columnDefinition = "TIMESTAMP WITH TIME ZONE")
    private Instant deliveryTime; // Thời gian giao hàng (20)
    private Integer warrantyTime; // Thời hạn bảo hành
    private String warrantyUnit; // Đơn vị bảo hành

    // Thông báo mời thầu trên cổng Portal
    private String noticeTemplate; // Mẫu thông báo mời thầu
    private String noticeTitle; // Tiêu đề gói thầu đăng tải
    @Column(columnDefinition = "TEXT")
    private String noticeContent; // Tiêu đề gói thầu đăng tải

    private String fundCode; // Mã nguồn vốn
    private Integer effectivePeriod; // Thời gian hiệu lực của gói thầu
    private Boolean isAltTechMethod; // Có áp dụng phương pháp kỹ thuật thay thế không
    private Boolean hasSubSpecialVendor; // Có nhà thầu phụ đăc biệt không
    @Column(length = 4000)
    private String scopeOfWorkHasSubVendor; // Phạm vi công việc của nhà thầu phụ đặc biệt
    private String orgName;
    private String evaluationMethod; // Phương pháp đánh giá Hồ sơ dự thầu
    private Double technicalScore; // Tỷ trọng điểm kỹ thuật
    private String scale; // Thang điểm

    @Column(columnDefinition = "TEXT")
    private String durationOfContract;

    private String evaluateTime;
    @Column(columnDefinition = "TIMESTAMP WITH TIME ZONE")
    private Instant expectedReleaseTime; //thời gian dự kiến phát hành
    @Column(columnDefinition = "TIMESTAMP WITH TIME ZONE")
    private Instant expectedExpireTime; //thời gian dự kiến hết hạn nộp hồ sơ
    @Column(columnDefinition = "TIMESTAMP WITH TIME ZONE")
    private Instant expectedApproveTime; //thời gian dự kiến phê duyệt kết quả lựa chọn
    @Column(columnDefinition = "TIMESTAMP WITH TIME ZONE")
    private Instant expectedContractTime; //thời gian dự kiến ký kết hợp đồng
    @Column(columnDefinition = "TIMESTAMP WITH TIME ZONE")
    private Instant estimateStartTime;
    private Integer partNumber;

    // quy trinh
    private String state;
    private Long processInstanceId;
    private String selectedVendor; //Lựa chọn nha cung cap
    private String selectionReason; //Thong tin nha cung cap duoc lua chon
    /** Hồ sơ chào giá chỉ định (mua sắm trực tiếp): báo giá NCC được chỉ định khi duyệt. */
    private Long selectedQuotationId;
}
