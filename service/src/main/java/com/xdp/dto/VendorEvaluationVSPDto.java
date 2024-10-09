package com.xdp.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.log4j.Log4j2;

import java.math.BigDecimal;
import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Log4j2
public class VendorEvaluationVSPDto {
    private String id;
    private String employeeId;
    private String employeeName;
    private String comment;
    private String vendorCode;
    private String vendorName;
    private String evaluationType;
    private String evaluationName;
    private String partCode;
    private String result;
    private String rank;
    private String statusNegotiation;
    private Long quotationPrice;
    private BigDecimal totalPrice;
    private String groupEvaluation;
    private String negotiationPass;
    private VspPartQuotationDto vspItems;
}
