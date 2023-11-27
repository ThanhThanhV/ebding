package com.xdp.command;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;
import lombok.extern.log4j.Log4j2;

import java.io.Serializable;
import java.util.List;

@Data
@SuperBuilder
@AllArgsConstructor
@NoArgsConstructor
@Log4j2
public class EvaluationDocumentDetailFinanceCreateCommand implements Serializable {
    private List<String> comment;
    private String evaluationType;
    private String evaluationName;
    private String employeeId;
    private String employeeName;
    private Long totalScore;
    private String partCode;
    private String reOffer;
    private boolean finalEvaluation;
    List<EvaluationDocumentDetailCommand> details;
}
