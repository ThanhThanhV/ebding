package com.xdp.model;

import com.xdp.dto.EvaluationVendorProcessDetailDto;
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
public class EvaluationVendorProcessDetail extends ExPersistableEntity<Long> {
    @Id
    @GenericGenerator(name = "id", strategy = "com.xdp.lib.generator.SnowflakeId")
    @GeneratedValue(generator = "id")
    private Long id;

    private BigDecimal score;
    private BigDecimal scorePercent;
    private BigDecimal result;
    private String description;
    private Long evaluationVendorProcessId;
    private Long evaluationVendorEvaluationCriteriaId;

    public static EvaluationVendorProcessDetail of(Long cid, String uid, EvaluationVendorProcessDetailDto dto) {
        return EvaluationVendorProcessDetail.builder()
                .score(dto.getScore())
                .scorePercent(dto.getScorePercent())
                .result(dto.getResult())
                .description(dto.getDescription())
                .evaluationVendorProcessId(dto.getEvaluationVendorProcessId())
                .evaluationVendorEvaluationCriteriaId(dto.getEvaluationVendorEvaluationCriteriaId())
                .companyId(cid)
                .createBy(uid)
                .build();
    }

    public static EvaluationVendorProcessDetailDto toDTO(Long cid, String uid, EvaluationVendorProcessDetail dto) {
        return EvaluationVendorProcessDetailDto.builder()
                .id((dto.getId()))
                .score(dto.getScore())
                .scorePercent(dto.getScorePercent())
                .result(dto.getResult())
                .description(dto.getDescription())
                .evaluationVendorProcessId(dto.getEvaluationVendorProcessId())
                .evaluationVendorEvaluationCriteriaId(dto.getEvaluationVendorEvaluationCriteriaId())
//                .companyId(cid)
//                .createBy(uid)
                .build();
    }

}