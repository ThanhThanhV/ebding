package com.xdp.model;

import com.xdp.event.AuditTrailListener;
import com.xdp.lib.annotation.IdSnowflake;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;
import org.hibernate.annotations.UuidGenerator;
import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.SQLRestriction;

import java.math.BigDecimal;
import java.time.Instant;

@EntityListeners({AuditTrailListener.class})
@Entity
@Data
@SuperBuilder
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(callSuper = false)
@Table(name = "bidding_vendor_evaluation")
@SQLDelete(sql = "UPDATE {h-schema}bidding_vendor_evaluation SET status = 0 WHERE id=? AND version = ?")
@SQLRestriction("status <> 0")
public class BiddingVendorEvaluation extends ExPersistableEntity<Long> {

    @Id
    @IdSnowflake
    @GeneratedValue(generator = "id")
    private Long id;

    @Column(name = "bidding_evaluation_result_summary_id", nullable = false)
    private Long bidEvaluationResultSummaryId;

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

    // Thông tin audit
    @Column(name = "evaluated_by", length = 50)
    private String evaluatedBy;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(columnDefinition = "TIMESTAMP WITH TIME ZONE", name = "evaluated_at")
    private Instant evaluatedAt;

    // Trạng thái: DRAFT, CONFIRMED
    @Column(length = 20)
    private String state;
}