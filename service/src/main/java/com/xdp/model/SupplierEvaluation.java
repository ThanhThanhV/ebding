package com.xdp.model;

import com.xdp.dto.SupplierEvaluationDto;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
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
@Table(name = "evaluation_vendor_process_detail")
@SQLDelete(sql = "UPDATE {h-schema}evaluation_vendor_process_detail  SET status = 0 WHERE id=? AND version = ?")
@Where(clause = "status <> 0")
public class SupplierEvaluation extends ExPersistableEntity<Long> {
    @Id
    @GenericGenerator(name = "id", strategy = "com.xdp.lib.generator.SnowflakeId")
    @GeneratedValue(generator = "id")
    private Long id;

    private BigDecimal score;
    private BigDecimal result;
    private Long supplierPreQualificationFormId;
    private Long evaluationCriteriaId;

    public static SupplierEvaluation of(Long cid, String uid, SupplierEvaluationDto req) {
        return SupplierEvaluation.builder()
                .score(req.getScore())
                .result(req.getResult())
                .evaluationCriteriaId(req.getEvaluationCriteriaId())
                .supplierPreQualificationFormId(req.getSupplierPreQualificationFormId())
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
                .supplierPreQualificationFormId(req.getSupplierPreQualificationFormId())
                .createBy(req.getCreateBy())
                .createDate(req.getCreateDate())
                .modifiedDate(req.getModifiedDate())
                .updateBy(req.getUpdateBy())
                .build();
    }
}