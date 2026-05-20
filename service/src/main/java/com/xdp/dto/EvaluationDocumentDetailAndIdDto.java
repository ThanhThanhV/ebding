package com.xdp.dto;

import com.xdp.model.EvaluationDocumentDetail;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;
import lombok.extern.slf4j.Slf4j;

import jakarta.persistence.Column;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.List;

@Data
@SuperBuilder
@AllArgsConstructor
@NoArgsConstructor
@Slf4j
public class EvaluationDocumentDetailAndIdDto implements Serializable {
    private String id;
    private String evaluationDocumentId;
    private String vendorCode;
    private String evaluationId;
    private String evaluationCode;
    private String pass;
    private Integer score;
    private Integer maxScore;
    private Integer minScore;
    @Column(columnDefinition = "nvarchar(500)")
    private String note;
    private BigDecimal value; //lưu về giá
    private String keyFinance;
    private String partCode;
    private String rootId;
}
