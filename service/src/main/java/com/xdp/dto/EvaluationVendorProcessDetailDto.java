package com.xdp.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.log4j.Log4j2;

import java.math.BigDecimal;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Log4j2
public class EvaluationVendorProcessDetailDto {
    private Long id;

    private BigDecimal score;
    private BigDecimal scorePercent;
    private BigDecimal result;
    private String description;
    private Long evaluationVendorProcessId;
    private Long evaluationVendorEvaluationCriteriaId;
}
