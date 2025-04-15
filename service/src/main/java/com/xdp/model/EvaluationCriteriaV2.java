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
@Table(name = "evaluation_criteria_v2")
/**
 * tiêu chí đánh giá
 * */
public class EvaluationCriteriaV2 extends PersistableEntity<String> {
    @Id
    @GeneratedValue(generator = "uuid")
    @GenericGenerator(name = "uuid", strategy = "uuid")
    private String id;
    //    ma tieu chi, ma phuong phap
    private String code;
    //    ten tieu chi, ten phuong phap
    // Dùng để map thông tin với bảng EvaluationCriteriaV2 bên MD
    private String refEvaluationCriteriaIdMd;
    @Column(columnDefinition = "varchar(4000)")
    private String name;

    // Diễn giải
    @Column(columnDefinition = "varchar(4000)")
    private String description;

    // Chi tiết yêu cầu
    @Column(columnDefinition = "varchar(4000)")
    private String requestDetail;

    private String evaluationTypeV2Id;

    // Trọng số
    private Integer percent;
    private Integer minScore;
    private Integer maxScore;
    private Boolean isPass;
}
