package com.xdp.command;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;
import lombok.extern.slf4j.Slf4j;
import lombok.extern.slf4j.Slf4j;

@Data
@SuperBuilder
@AllArgsConstructor
@NoArgsConstructor
@Slf4j
public class EvaluationCriteriaV2Command {
    private String id;
    // Dùng để map thông tin với bảng EvaluationCriteriaV2 bên MD
    private String refEvaluationCriteriaIdMd;
    private String evaluationTypeV2Id;
    //    ma tieu chi, ma phuong phap
    private String code;
    //    ten tieu chi, ten phuong phap
    private String name;
    // Diễn giải
    private String description;
    // Chi tiết yêu cầu
    private String requestDetail;
    // Trọng số
    private Integer percentScore;
    private Integer minScore;
    private Integer maxScore;
    private Boolean isPass;
}
