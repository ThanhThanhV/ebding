package com.xdp.model;

import com.xdp.lib.models.PersistableEntity;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;
import org.hibernate.annotations.GenericGenerator;

import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.Id;
import javax.persistence.Table;

@Entity
@Data
@SuperBuilder
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(callSuper = false)
@Table(name = "evaluation_criteria")
public class EvaluationCriteria extends PersistableEntity<String> {
    @Id
    @GeneratedValue(generator = "uuid")
    @GenericGenerator(name = "uuid", strategy = "uuid")
    private String id;
    private String evaluationTypeId;
    private String evaluationId;
    private String description; //mô tả
    private String request; //yêu cầu
    private String evaluationContent;//nội dung đánh giá
    private String evaluationRequest;//nội dung yêu cầu
    private Integer score; //mức điểm
    private String note; //ghi chú
    private String criteria;// tiêu chí
    private String role; // vị trí
    private String totalExperience; //tổng số năm kinh nghiệm
    private String sameExperience;// kinh nghiệm tương tự
    private String qualification; // trình độ chuyên môn
    private String target; // chỉ tiêu
    private Integer totalScore;// tổng điểm
}
