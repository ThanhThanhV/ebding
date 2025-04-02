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
    private Boolean hasCriteriaDiameter;
    private Boolean hasCriteriaSpread;
    private Boolean hasCriteriaHeight;
    private Boolean hasCriteriaOther;
    private Date criteriaDeliveryTime;
    private Boolean hasCriteriaPaymentMethod;
    private Double advanceRate;
    private Double paymentTime;
    private Boolean isPassDiameter;
    private Boolean isPassSpread;
    private Boolean isPassHeight;
    private Boolean isPassOther;
    private Boolean isPassDeliveryTime;
    private Boolean isPassPaymentMethod;
    private String type;

    public static BiddingEvaluationCriteria of(Long cid, String uid, Long id, BiddingEvaluationCriteriaDto dto) {
        return BiddingEvaluationCriteria.builder()
                .id(dto.getId() == null ? null : dto.getId())
                .companyId(dto.getCompanyId() == null ? cid : dto.getCompanyId())
                .createBy(dto.getCreateBy() == null ? uid : dto.getCreateBy())
                .createDate(dto.getCreateDate() == null ? new Date() : dto.getCreateDate())
                .biddingEvaluationId(id)
                .hasCriteriaDiameter(dto.getHasCriteriaDiameter())
                .hasCriteriaSpread(dto.getHasCriteriaSpread())
                .hasCriteriaHeight(dto.getHasCriteriaHeight())
                .hasCriteriaOther(dto.getHasCriteriaOther())
                .isPassHeight(dto.getIsPassHeight())
                .isPassSpread(dto.getIsPassSpread())
                .isPassDiameter(dto.getIsPassDiameter())
                .isPassOther(dto.getIsPassOther())
                .criteriaDeliveryTime(dto.getCriteriaDeliveryTime())
                .hasCriteriaPaymentMethod(dto.getHasCriteriaPaymentMethod())
                .advanceRate(dto.getAdvanceRate())
                .paymentTime(dto.getPaymentTime())
                .isPassDeliveryTime(dto.getIsPassDeliveryTime())
                .isPassPaymentMethod(dto.getIsPassPaymentMethod())
                .type(dto.getType())
                .build();
    }

}
