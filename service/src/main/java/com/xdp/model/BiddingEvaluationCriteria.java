package com.xdp.model;

import com.xdp.dto.BiddingEvaluationCriteriaDto;
import com.xdp.dto.BiddingEvaluationItemDto;
import com.xdp.event.AuditTrailListener;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;
import org.hibernate.annotations.GenericGenerator;
import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.Where;

import java.util.Date;

@EntityListeners(AuditTrailListener.class)
@Entity
@Data
@SuperBuilder
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(callSuper = false)
@Table(name = "bidding_evaluation_criteria")
@SQLDelete(sql = "UPDATE {h-schema}bidding_evaluation_criteria SET status = 0 WHERE id=? AND version = ?")
@Where(clause="status <> 0")
public class BiddingEvaluationCriteria extends ExPersistableEntity<Long> {
    @Id
    @GenericGenerator(name = "id", strategy = "com.xdp.lib.generator.SnowflakeId")
    @GeneratedValue(generator = "id")
    private Long id;
    //khoá ngoại của bảng BiddingEvaluation
    private Long biddingEvaluationId;
    private String evaluationCriteriaId;
    private Boolean isSatisfied;
    @Column(name = "vendor_note", columnDefinition = "TEXT")
    private String vendorNote;
    private Double score;
    private Boolean isPassed;
    @Column(name = "note", columnDefinition = "TEXT")
    private String note;
    private String refTypeId;

    public static BiddingEvaluationCriteria of(Long cid, String uid, Long id, BiddingEvaluationCriteriaDto dto) {
        return BiddingEvaluationCriteria.builder()
                .id(dto.getId() == null ? null : dto.getId())
                .companyId(dto.getCompanyId() == null ? cid : dto.getCompanyId())
                .createBy(dto.getCreateBy() == null ? uid : dto.getCreateBy())
                .createDate(dto.getCreateDate() == null ? new Date() : dto.getCreateDate())
                .biddingEvaluationId(id)
                .evaluationCriteriaId(dto.getEvaluationCriteriaId())
                .updateBy(dto.getUpdateBy() == null ? uid : dto.getUpdateBy())
                .modifiedDate(dto.getModifiedDate() == null ? new Date() : dto.getModifiedDate())
                .status(dto.getStatus() == null ? 1 : dto.getStatus())
                .score(dto.getScore())
                .note(dto.getNote())
                .vendorNote(dto.getVendorNote())
                .isSatisfied(dto.getIsSatisfied())
                .isPassed(dto.getIsPassed())
                .refTypeId(dto.getRefTypeId())
                .build();
    }

}
