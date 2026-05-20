package com.xdp.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;
import lombok.extern.slf4j.Slf4j;

@Data
@SuperBuilder
@AllArgsConstructor
@NoArgsConstructor
@Slf4j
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
