package com.xdp.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.math.BigDecimal;
import java.time.Instant;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Slf4j
public class SupplierEvaluationDto {
    private Long id;
    private BigDecimal score;
    private BigDecimal result;
    private Long supplierPQFId; // supplierPreQualificationFormId
    private Long evaluationCriteriaId;

    private String createBy;
    private Instant createDate;
    private String updateBy;
    private Instant modifiedDate;
}
