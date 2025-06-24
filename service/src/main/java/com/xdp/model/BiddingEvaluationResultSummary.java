package com.xdp.model;

import com.xdp.event.AuditTrailListener;
import com.xdp.event.ChangeBidStateListener;
import com.xdp.workflow.sdk.model.WorkflowProcess;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;
import org.hibernate.annotations.GenericGenerator;
import org.hibernate.annotations.Where;

@EntityListeners({ChangeBidStateListener.class})
@Entity
@Data
@SuperBuilder
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(callSuper = false)
@Table(name = "bidding_evaluation_result_summary")
@Where(clause = "status <> 0")
public class BiddingEvaluationResultSummary extends ExPersistableEntity<Long> implements WorkflowProcess {

    @Id
    @GenericGenerator(name = "id", strategy = "com.xdp.lib.generator.SnowflakeId")
    @GeneratedValue(generator = "id")
    private Long id;
    @Column(unique = true, nullable = false)
    private String biddingCode;
    @Column(nullable = false)
    private String evaluationMethod; // lowest_price, combined_technical_price
    private Integer technicalWeight; // Tỷ trọng kỹ thuật %
    private Integer financialWeight; // Tỷ trọng tài chính %
    @Column(length = 1000)
    private String notes;

    private String state;
    private Long processInstanceId;

}