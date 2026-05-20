package com.xdp.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.math.BigDecimal;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Slf4j
public class EvaluationVendorProcessDetailDto {
    private Long id;

    private BigDecimal score;
    private BigDecimal scorePercent;
    private BigDecimal result;
    private String description;
    private Long evaluationVendorProcessId;
    private Long evaluationVendorEvaluationCriteriaId;
}
