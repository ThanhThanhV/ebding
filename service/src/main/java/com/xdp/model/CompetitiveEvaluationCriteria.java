package com.xdp.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;
import org.hibernate.annotations.GenericGenerator;
import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.Where;

// Kết quả đánh giá tiêu chí kỹ thuật: mỗi row = 1 loại tiêu chí + 1 NCC
@Entity
@Data
@SuperBuilder
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(callSuper = false)
@Table(name = "competitive_evaluation_criteria")
@SQLDelete(sql = "UPDATE {h-schema}competitive_evaluation_criteria SET status = 0 WHERE id=? AND version = ?")
@Where(clause = "status <> 0")
public class CompetitiveEvaluationCriteria extends ExPersistableEntity<Long> {

    @Id
    @GenericGenerator(name = "id", strategy = "com.xdp.lib.generator.SnowflakeId")
    @GeneratedValue(generator = "id")
    private Long id;

    private Long evaluationId;
    private String loaiTieuChiDanhGia;
    private String vendorCode;
    private String result; // "Đạt" / "Không đạt"
}
