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
import java.math.BigDecimal;
import java.time.Instant;
@EntityListeners(AuditTrailListener.class)
@Entity
@Data
@SuperBuilder
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(callSuper = false)
@Table(name = "evaluation_document")
@SQLDelete(sql = "UPDATE {h-schema}evaluation_document SET status = 0 WHERE id=? AND version = ?")
@SQLRestriction("status <> 0")
public class EvaluationDocument extends ExPersistableEntity<String> {
    @Id

        @GeneratedValue
    @UuidGenerator
    private String id;
    private String type; // tài chính hay kĩ thuật
    private String employeeId; // người đánh giá
    @Column(columnDefinition = "varchar(255)")
    private String employeeName; // người đánh giá
    private String vendorCode; // mã nhà thầu đánh giá
    @Column(columnDefinition = "varchar(255)")
    private String vendorName; // mã nhà thầu đánh giá
    private String vendorShortName; // mã nhà thầu đánh giá
    private String biddingCode; // mã gói thầu
    private String evaluationId; // loại đánh giá, lưu id
    private String evaluationType; // loại đánh giá, lưu id
    private Boolean isChange; // loại đánh giá, lưu id
    @Column(columnDefinition = "varchar(4000)")
    private String evaluationName; // tên loại đánh giá
    @Column(columnDefinition = "varchar(255)")
    private String evaluationMethod; // phương pháp đánh giá
    private String result; // kết quả
    private boolean done; // hoàn thành đánh giá hay chưa
    @Column(columnDefinition = "TIMESTAMP WITH TIME ZONE")
    private Instant evaluationDate; // ngày đánh giá
    private String rank; // xếp hạng
    @Column(columnDefinition = "varchar(4000)")
    private String comment; // ý kiến
    private Long totalPrice; // tổng điểm
    private Long totalScore; // tổng điểm
    private Long techScore; // tổng điểm
    private Integer maxScore; // điểm tối thiểu
    private Integer minScore; // điểm tối đá
    private String state; // trạng thái trình kí
    private BigDecimal quotationPrice; // báo giá phía portal
    private BigDecimal salePrice; // báo giá phía portal
    private BigDecimal afterPrice; // báo giá phía portal
    private Boolean finalEvaluation; // có p người đánh giá cuối k
    private String partCode;
    private String statusNegotiation;
    private String groupEvaluation;
    private String reOffer;
    private Integer task; // để đánh dấu xem là version nào
    private String versionBidding; // để đánh dấu xem là version nào
    private Boolean active; // trạng thái xem có đang bị active hay inactive
    private Integer numberEva; // số thứ tự của đánh giá
    private Boolean splitPart;
}
