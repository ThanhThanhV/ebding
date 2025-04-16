package com.xdp.model;

import com.xdp.lib.models.PersistableEntity;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;
import org.hibernate.annotations.GenericGenerator;

@Entity
@Data
@SuperBuilder
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(callSuper = false)
@Table(name = "evaluation_type_v2")
/**
 * Loại tiêu chí đánh giá
 *
 * [1] loại tiêu chí đánh giá (EvaluationTypeV2) có [N] tiêu chí (EvaluationCriteriaV2)
 * */
public class EvaluationTypeV2 extends PersistableEntity<String> {
    @Id
    @GeneratedValue(generator = "uuid")
    @GenericGenerator(name = "uuid", strategy = "uuid")
    private String id;
    private String code;
    @Column(columnDefinition = "varchar(1000)")
    private String name;
    // Dùng để map thông tin với bảng EvaluationTypeV2 bên MD
    private String refEvaluationTypeIdMd;
    private String evaluationFormV2Id;
    //Phương thức đánh giá:
    // Với method = 1 (Điểm) ->> EvaluationCriteriaV2 có các trường: minScore, maxScore, percent
    // Với method = 2 (Đạt/ Không đạt) ->> EvaluationCriteriaV2 có trường: isPass
    private Integer evaluationMethod;
}
