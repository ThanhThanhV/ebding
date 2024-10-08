package com.xdp.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;
import lombok.extern.log4j.Log4j2;

@Data
@SuperBuilder
@AllArgsConstructor
@NoArgsConstructor
@Log4j2
public class EvaluationDocumentProcessDto {
    private Long id;

    private String evaluationId;

    private String evaluationType;
    //
    private String biddingCode;

    private String vendor;

    private String state;

    private Long processInstanceId;

    private String edpState;

}
