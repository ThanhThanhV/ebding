package com.xdp.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.log4j.Log4j2;

import java.math.BigDecimal;
import java.util.Date;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Log4j2
public class SupplierEvaluationDto {
    private Long id;
    private BigDecimal score;
    private BigDecimal result;
    private Long supplierPQFId; // supplierPreQualificationFormId
    private Long evaluationCriteriaId;

    private String createBy;
    private Date createDate;
    private String updateBy;
    private Date modifiedDate;
}
