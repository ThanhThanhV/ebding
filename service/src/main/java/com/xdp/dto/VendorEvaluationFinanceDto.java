package com.xdp.dto;

import com.xdp.model.EvaluationDocumentDetail;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.log4j.Log4j2;

import java.util.Date;
import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Log4j2
public class VendorEvaluationFinanceDto {
    private String employeeId;
    private String employeeName;
    private String comment;
    private String vendorCode;
    private String vendorName;
    private String evaluationType;
    private Date evaluationDate;
    private String evaluationName;
    private String result;
    private String rank;
    private String id;
    private Boolean change;
    private List<VendorEvaluationFinancePartDto> details;
}
