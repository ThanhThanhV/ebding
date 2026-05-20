package com.xdp.dto;

import com.xdp.model.EvaluationDocumentDetail;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.time.Instant;
import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Slf4j
public class VendorEvaluationFinanceDto {
    private String employeeId;
    private String employeeName;
    private String comment;
    private String vendorCode;
    private String vendorName;
    private String evaluationType;
    private Instant evaluationDate;
    private String evaluationName;
    private String result;
    private String rank;
    private String id;
    private Boolean change;
    private List<VendorEvaluationFinancePartDto> details;
}
