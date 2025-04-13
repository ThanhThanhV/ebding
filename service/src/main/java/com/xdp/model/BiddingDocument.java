package com.xdp.model;

import com.xdp.event.AuditTrailListener;
import com.xdp.lib.models.PersistableEntity;
import com.xdp.workflow.sdk.model.WorkflowProcess;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;
import org.hibernate.annotations.GenericGenerator;
import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.Where;

import jakarta.persistence.*;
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
/**
 * Hồ sơ mua sắm / Hồ sơ mua sắm
 *
 * [1] Hồ sơ mua sắm / Hồ sơ mua sắm (BiddingDocument) có [1] bộ tiêu chí đánh giá (EvaluationFormV2)
 * */
public class BiddingDocument extends ExPersistableEntity<Long> implements WorkflowProcess{
    @Id
    @GenericGenerator(name = "id",strategy = "com.xdp.lib.generator.SnowflakeId")
    @GeneratedValue(generator = "id")
    private Long id;
    private String biddingId;
    private String biddingCode;
    private String typeDocument;
    private String code;
    private Date biddingDocumentReleaseDate;
    private String numberDecision;
    @Column(columnDefinition = "varchar(400)")
    private String biddingDocumentName;
    @Column(columnDefinition = "varchar(500)")
    private String biddingType; //Hình thức lựa chọn nhà thầu
    @Column(columnDefinition = "varchar(500)")
    private String biddingMethod;
    @Column(columnDefinition = "varchar(2000)")
    private String sourceFund;
    @Column(columnDefinition = "varchar(500)")
    private String contractMethod;
    private String processTime; // thời gian thực hiện hợp đồng
    private Long effectiveBiddingDocumentTime; // thời gian hiệu lực của HSDT
    private String effectiveBiddingDocumentUnit; // đơn vị hiệu lực của HSDT
    private Long warrantyTime;// cho HSYC // thời hạn bảo hành
    @Column(columnDefinition = "varchar(255)")
    private String warrantyUnit;// cho HSYC // đơn vị thời hạn bảo hành
    @Column(columnDefinition = "varchar(500)")
    private String serviceLocation;// cho HSYC // địa điểm giao hàng (cả cho mời chào giá)
    @Column(columnDefinition = "varchar(1000)")
    private String bidCoverValue; // đảm bảo sự thầu
    @Column(columnDefinition = "varchar(400)")
    private String bidCoverUnit;
    private Long bidEffectiveCoverTime; // hiệu lực đảm bảo dự thầu, hiệu lực báo giá (cả cho mời chào giá)
    private String bidEffectiveCoverUnit; // đơn vị hiệu lực báo giá (cả cho mời chào giá)
    @Column(columnDefinition = "varchar(255)")
    private String multiPartBidding; // gói thầu đc chia thành nhiều phần
    @Column(columnDefinition = "varchar(255)")
    private String conductSurvey; // tổ chức khảo sát hiện trường
    @Column(columnDefinition = "varchar(400)")
    private String alternativeTechnicalPlan; //nộp phương án kỹ thuật
    private Date closedBiddingDate;
    private Date openedBiddingDate;
    @Column(columnDefinition = "varchar(255)")
    private String specialSubvendor;
    @Column(columnDefinition = "varchar(1000)")
    private String rangeWorkingForSubvendor;
    private String evaluationId; // tiêu chuẩn đánh giá
    @Column(columnDefinition = "varchar(255)")
    private String rangeWorking; // phạm vi công việc
    private String bdState;
    private String vendorSelectionId;
    @Column(columnDefinition = "varchar(2001)")
    private String otherSourceFund;

    // công văn mời chào giá
    @Column(columnDefinition = "varchar(255)")
    private String currencyCode;
    @Column(columnDefinition = "text")
    private String notes;
    @Column(columnDefinition = "text")
    private String payExpire;
    private Date submitExpire; // thời điểm hết hạn nộp chào giá
    @Column(columnDefinition = "text")
    private String receiveLocal;
    @Column(columnDefinition = "text")
    private String contact;
    @Column(columnDefinition = "text")
    private String requireContent; // yêu cầu
    @Column(columnDefinition = "text")
    private String handoverTime; //Thời gian bàn giao (cả cho mời chào giá)

    // quy trinh
    private String state;
    private Long processInstanceId;
}
