package com.xdp.command;

import com.xdp.bsrlib.command.SendEmailCommand;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;
import lombok.extern.log4j.Log4j2;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Set;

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
    //TODO check reOffer
    private Integer reOffer = 0; // tổng điểm
}
