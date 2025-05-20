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

import java.math.BigDecimal;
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
 * Hồ sơ mua sắm
 *
 * [1] Hồ sơ mua sắm (BiddingDocument) có [1] bộ tiêu chí đánh giá (EvaluationFormV2)
 * */
public class BiddingDocument extends ExPersistableEntity<Long> implements WorkflowProcess{
    @Id
    @GenericGenerator(name = "id",strategy = "com.xdp.lib.generator.SnowflakeId")
    @GeneratedValue(generator = "id")

    private Long id;
    // Thông tin yêu cầu của gói thầu
    private String code;
    private String biddingPackageName; // Tên gói thầu
    private String biddingId;
    private String biddingCode;
    private String type; // loại HSMT, HSYC
    private String conductSurvey; // Tổ chức khảo sát hiện trường (15)
    private Date documentReleaseDate; // Thời điểm phát hành HSMT (2)
    private Date bidClosingTime; // Thời điểm đóng thầu (19)
    private Date bidOpeningTime; // Thời điểm mở thầu (20)
    private BigDecimal bidSecurityAmount; // Giá trị bảo lãnh dự thầu (17)
    private Long bidSecurityValidity; // Thời hạn hiệu lực của bảo lãnh
    private String biddingType; // Hình thức LCNT
    private String biddingMethod; // Phương thức LCNT

    // Thông tin yêu cầu của hợp đồng mua sắm
    private String contractType; // Hình thức hợp đồng (8)
    private Long contractValidity; // Thời gian hiệu lực của hợp đồng
    private String deliveryLocation; // Địa điểm giao hàng
    private Date deliveryTime; // Thời gian giao hàng (20)
    private Integer warrantyTime; // Thời hạn bảo hành
    private String warrantyUnit; // Đơn vị bảo hành

    // Thông báo mời thầu trên cổng Portal
    private String noticeTemplate; // Mẫu thông báo mời thầu
    private String biddingTitle; // Tiêu đề gói thầu đăng tải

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
