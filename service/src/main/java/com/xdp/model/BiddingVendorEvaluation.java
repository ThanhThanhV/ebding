package com.xdp.model;

import com.xdp.event.AuditTrailListener;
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

@EntityListeners({AuditTrailListener.class})
@Entity
@Data
@SuperBuilder
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(callSuper = false)
@Table(name = "bidding_vendor_evaluation")
@SQLDelete(sql = "UPDATE {h-schema}bidding_vendor_evaluation SET status = 0 WHERE id=? AND version = ?")
@Where(clause="status <> 0")
public class BiddingVendorEvaluation extends ExPersistableEntity<Long> {

    @Id
    @GenericGenerator(name = "id", strategy = "com.xdp.lib.generator.SnowflakeId")
    @GeneratedValue(generator = "id")
    private Long id;

    @Column(nullable = false)
    private Long biddingDocumentId; // ID của hồ sơ mời thầu

    @Column(nullable = false, length = 50)
    private String vendorCode; // Mã nhà thầu

    // 2 trường editable - người dùng nhập
    @Column(name = "eligibility_result")
    private Boolean eligibilityResult; // bd_eligibility_criteria

    @Column(name = "technical_result")
    private Boolean technicalResult; // bd_technical_criteria

    // 3 trường tính toán - frontend gửi lên
    @Column(name = "total_price", precision = 19, scale = 2)
    private BigDecimal totalPrice; // bd_total_price

    @Column(name = "total_score", precision = 5, scale = 2)
    private BigDecimal totalScore; // bd_score (có thể null cho phương pháp giá thấp nhất)

    @Column(name = "total_score_text", length = 50)
    private String totalScoreText; // "Không áp dụng" cho phương pháp giá thấp nhất

    @Column(name = "vendor_ranking")
    private Integer vendorRanking; // bd_rank

    // Thông tin phương pháp đánh giá
    @Column(name = "evaluation_method", length = 50)
    private String evaluationMethod; // lowest_price, combined_technical_price

    @Column(name = "technical_weight")
    private Integer technicalWeight; // Tỷ trọng kỹ thuật (%)

    @Column(name = "financial_weight")
    private Integer financialWeight; // Tỷ trọng tài chính (%)

    // Thông tin audit
    @Column(name = "evaluated_by", length = 50)
    private String evaluatedBy;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "evaluated_at")
    private Date evaluatedAt;

    @Column(length = 1000)
    private String notes;

    // Trạng thái: DRAFT, CONFIRMED
    @Column(length = 20)
    private String state;
}