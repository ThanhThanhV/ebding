package com.xdp.model;

import com.xdp.dto.BiddingEvaluationCriteriaDto;
import com.xdp.event.AuditTrailListener;
import com.xdp.lib.annotation.IdSnowflake;
import com.xdp.utils.enums.EvaluationCriteriaType;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;
import org.hibernate.annotations.UuidGenerator;
import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.SQLRestriction;

import java.time.Instant;

//@EntityListeners(AuditTrailListener.class)
@Entity
@Data
@SuperBuilder
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(callSuper = false)
@Table(name = "bidding_evaluation_criteria")
@SQLDelete(sql = "UPDATE {h-schema}bidding_evaluation_criteria SET status = 0 WHERE id=? AND version = ?")
@SQLRestriction("status <> 0")
public class BiddingEvaluationCriteria extends ExPersistableEntity<Long> {
    @Id
    @IdSnowflake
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

    @Enumerated(EnumType.STRING)
    private EvaluationCriteriaType evaluationCriteriaType; // loại tài chính, kỹ thuật

    public static BiddingEvaluationCriteria of(Long cid, String uid, Long id, BiddingEvaluationCriteriaDto dto) {
        return BiddingEvaluationCriteria.builder().id(dto.getId() == null ? null : dto.getId()).companyId(dto.getCompanyId() == null ? cid : dto.getCompanyId()).createBy(dto.getCreateBy() == null ? uid : dto.getCreateBy()).createDate(dto.getCreateDate() == null ? Instant.now() : dto.getCreateDate()).biddingEvaluationId(id).evaluationCriteriaId(dto.getEvaluationCriteriaId()).updateBy(dto.getUpdateBy() == null ? uid : dto.getUpdateBy()).modifiedDate(dto.getModifiedDate() == null ? Instant.now() : dto.getModifiedDate()).status(dto.getStatus() == null ? 1 : dto.getStatus()).score(dto.getScore()).evaluationCriteriaType(dto.getEvaluationCriteriaType()).note(dto.getNote()).vendorNote(dto.getVendorNote()).isSatisfied(dto.getIsSatisfied()).isPassed(dto.getIsPassed()).refTypeId(dto.getRefTypeId()).build();
    }

}
