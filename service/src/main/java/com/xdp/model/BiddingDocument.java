package com.xdp.model;

import com.xdp.event.AuditTrailListener;
import com.xdp.lib.models.PersistableEntity;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;
import org.hibernate.annotations.GenericGenerator;
import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.Where;

import javax.persistence.*;
import java.util.Date;
@EntityListeners(AuditTrailListener.class)
@Entity
@Data
@SuperBuilder
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(callSuper = false)
@Table(name = "bidding_document")
@SQLDelete(sql = "UPDATE {h-schema}bidding_document SET status = 0 WHERE id=? AND version = ?")
@Where(clause="status <> 0")
public class BiddingDocument extends ExPersistableEntity<String> {
    @Id
    @GeneratedValue(generator = "uuid")
    @GenericGenerator(name = "uuid", strategy = "uuid")
    private String id;
    private String biddingId;
    private String biddingCode;
    private String typeDocument;
    private String code;
    private Date biddingDocumentReleaseDate;
    private String numberDecision;
    @Column(columnDefinition = "nvarchar(255)")
    private String biddingDocumentName;
    @Column(columnDefinition = "nvarchar(500)")
    private String biddingType; //Hình thức lựa chọn nhà thầu
    @Column(columnDefinition = "nvarchar(500)")
    private String biddingMethod;
    @Column(columnDefinition = "nvarchar(2000)")
    private String sourceFund;
    @Column(columnDefinition = "nvarchar(500)")
    private String contractMethod;
    private String processTime; // thời gian thực hiện hợp đồng
    private Long effectiveBiddingDocumentTime; // thời gian hiệu lực của HSDT
    private String effectiveBiddingDocumentUnit; // đơn vị hiệu lực của HSDT
    private Long warrantyTime;// cho HSYC // thời hạn bảo hành
    @Column(columnDefinition = "nvarchar(255)")
    private String warrantyUnit;// cho HSYC // đơn vị thời hạn bảo hành
    @Column(columnDefinition = "nvarchar(500)")
    private String serviceLocation;// cho HSYC // địa điểm giao hàng (cả cho mời chào giá)
    private String bidCoverValue; // đảm bảo sự thầu
    @Column(columnDefinition = "nvarchar(255)")
    private String bidCoverUnit;
    private Long bidEffectiveCoverTime; // hiệu lực đảm bảo dự thầu, hiệu lực báo giá (cả cho mời chào giá)
    private String bidEffectiveCoverUnit; // đơn vị hiệu lực báo giá (cả cho mời chào giá)
    @Column(columnDefinition = "nvarchar(255)")
    private String multiPartBidding; // gói thầu đc chia thành nhiều phần
    @Column(columnDefinition = "nvarchar(255)")
    private String conductSurvey; // tổ chức khảo sát hiện trường
    @Column(columnDefinition = "nvarchar(255)")
    private String alternativeTechnicalPlan; //nộp phương án kỹ thuật
    private Date closedBiddingDate;
    private Date openedBiddingDate;
    @Column(columnDefinition = "nvarchar(255)")
    private String specialSubvendor;
    @Column(columnDefinition = "nvarchar(4000)")
    private String rangeWorkingForSubvendor;
    private String evaluationId; // tiêu chuẩn đánh giá
    @Column(columnDefinition = "nvarchar(4000)")
    private String rangeWorking; // phạm vi công việc
    private String state;
    private String vendorSelectionId;
    @Column(columnDefinition = "nvarchar(2001)")
    private String otherSourceFund;

    // công văn mời chào giá
    @Column(columnDefinition = "nvarchar(255)")
    private String currencyCode;
    @Column(columnDefinition = "nvarchar(MAX)")
    private String notes;
    @Column(columnDefinition = "nvarchar(MAX)")
    private String payExpire;
    private Date submitExpire; // thời điểm hết hạn nộp chào giá
    @Column(columnDefinition = "nvarchar(MAX)")
    private String receiveLocal;
    @Column(columnDefinition = "nvarchar(MAX)")
    private String contact;
    @Column(columnDefinition = "nvarchar(MAX)")
    private String requireContent; // yêu cầu
    @Column(columnDefinition = "nvarchar(MAX)")
    private String handoverTime; //Thời gian bàn giao (cả cho mời chào giá)
}
