package com.xdp.command;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;
import lombok.extern.log4j.Log4j2;

import java.io.Serializable;
import java.math.BigDecimal;

@Data
@SuperBuilder
@AllArgsConstructor
@NoArgsConstructor
@Log4j2
public class EvaluationDocumentDetailCommand implements Serializable {
    private String id;
    private String pass;
    private Integer score;
    private Integer maxScore;
    private Integer minScore;
    private String note;
    private String evaluationDocumentId;
    private String evaluationId;
    private String evaluationCode;
    private BigDecimal value;
    private String text;
    private String keyFinance;
    private String vendorCode;
    private String partCode;
    private Integer belong;
    private String parentNumber;
    private String indexNumber;
}
