package com.xdp.command;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;
import lombok.extern.slf4j.Slf4j;

import java.io.Serializable;
import java.util.List;

@Data
@SuperBuilder
@AllArgsConstructor
@NoArgsConstructor
@Slf4j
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
