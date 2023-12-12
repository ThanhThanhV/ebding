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
public class EvaluationDocumentCommand implements Serializable {
    private String employeeId;
    private String employeeName;
    private String vendorCode;
    private String vendorName;
    private String vendorShortName;
    private String biddingCode;
    private String evaluationId;
    private String evaluationType;
    private String evaluationName;
    private String evaluationMethod;
    private String result;
    private boolean done;
    private String comment;
    private Long totalScore;
    private Integer maxScore; // tổng điểm
    private Integer minScore; // tổng điểm
    private String type; // TC/KT
    private boolean finalEvaluation;
    private String partCode;
    private String groupEvaluation;
    private BigDecimal quotationPrice;
    private BigDecimal salePrice;
    private Integer task;
    //TODO check reOffer
    private String reOffer;
    private Integer numberEva;
    private Boolean isChange;
    private Boolean splitPart;
}
