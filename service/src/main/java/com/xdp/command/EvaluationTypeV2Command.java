package com.xdp.command;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;
import lombok.extern.log4j.Log4j2;

import java.util.List;

@Data
@SuperBuilder
@AllArgsConstructor
@NoArgsConstructor
@Log4j2
public class EvaluationTypeV2Command {
    private String id;
    private String code;
    private String name;
    private String evaluationFormV2Id;
    // Dùng để map thông tin với bảng EvaluationTypeV2 bên MD
    private String refEvaluationTypeIdMd;
    //Phương thức đánh giá:
    // Với method = 1 (Điểm) ->> EvaluationCriteriaV2 có các trường: minScore, maxScore, percent
    // Với method = 2 (Đạt/ Không đạt) ->> EvaluationCriteriaV2 có trường: isPass
    private Integer evaluationMethod;
    private List<EvaluationCriteriaV2Command> evaluationCriteria;
}
