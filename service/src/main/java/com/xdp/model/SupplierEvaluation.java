package com.xdp.model;

import com.xdp.dto.SupplierEvaluationDto;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;
import org.hibernate.annotations.GenericGenerator;
import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.Where;

import java.math.BigDecimal;

@Entity
@Data
@SuperBuilder
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(callSuper = false)
@Table(name = "supplier_evaluation")
@SQLDelete(sql = "UPDATE {h-schema}supplier_evaluation  SET status = 0 WHERE id=? AND version = ?")
@Where(clause = "status <> 0")
public class SupplierEvaluation extends ExPersistableEntity<Long> {
    @Id
    @GenericGenerator(name = "id", strategy = "com.xdp.lib.generator.SnowflakeId")
    @GeneratedValue(generator = "id")
    private Long id;

    private BigDecimal score;
    private BigDecimal result;
    @Column(name = "supplier_pqf_id")
    private Long supplierPQFId; //supplierPreQualificationFormId
    private Long evaluationCriteriaId;

    public static SupplierEvaluation of(Long cid, String uid, SupplierEvaluationDto req) {
        return SupplierEvaluation.builder()
                .score(req.getScore())
                .result(req.getResult())
                .evaluationCriteriaId(req.getEvaluationCriteriaId())
                .supplierPQFId(req.getSupplierPQFId())
                .companyId(cid)
                .createBy(uid)
                .build();
    }

    public static SupplierEvaluationDto toDTO(SupplierEvaluation req) {
        return SupplierEvaluationDto.builder()
                .id((req.getId()))
                .score(req.getScore())
                .result(req.getResult())
                .evaluationCriteriaId(req.getEvaluationCriteriaId())
                .supplierPQFId(req.getSupplierPQFId())
                .createBy(req.getCreateBy())
                .createDate(req.getCreateDate())
                .modifiedDate(req.getModifiedDate())
                .updateBy(req.getUpdateBy())
                .build();
    }
}