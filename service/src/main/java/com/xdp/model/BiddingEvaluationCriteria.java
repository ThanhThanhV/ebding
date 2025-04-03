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
    @Column(length = 800)
    private String content;
    @Column(length = 800)
    private String description;
    @Column(length = 800)
    private String detail;
    private Boolean isSatisfied;
    private Boolean isPassed;
    private String type;

    public static BiddingEvaluationCriteria of(Long cid, String uid, Long id, BiddingEvaluationCriteriaDto dto) {
        return BiddingEvaluationCriteria.builder()
                .id(dto.getId() == null ? null : dto.getId())
                .companyId(dto.getCompanyId() == null ? cid : dto.getCompanyId())
                .createBy(dto.getCreateBy() == null ? uid : dto.getCreateBy())
                .createDate(dto.getCreateDate() == null ? new Date() : dto.getCreateDate())
                .biddingEvaluationId(id)
                .updateBy(dto.getUpdateBy() == null ? uid : dto.getUpdateBy())
                .modifiedDate(dto.getModifiedDate() == null ? new Date() : dto.getModifiedDate())
                .status(dto.getStatus() == null ? 1 : dto.getStatus())
                .content(dto.getContent())
                .description(dto.getDescription())
                .detail(dto.getDetail())
                .isSatisfied(dto.getIsSatisfied())
                .isPassed(dto.getIsPassed())
                .type(dto.getType())
                .build();
    }

}
