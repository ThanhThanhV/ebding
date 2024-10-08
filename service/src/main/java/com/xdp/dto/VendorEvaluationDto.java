package com.xdp.dto;

import com.xdp.model.EvaluationDocumentDetail;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.log4j.Log4j2;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Log4j2
public class VendorEvaluationDto {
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
    private BigDecimal quotationPrice;
    private BigDecimal quotationPriceSSL;
    private BigDecimal totalPrice;
    private String groupEvaluation;
    private String negotiationPass;
    private String submitMethod;
    private String evaluationState;
    private Date submitDate;
    private String state;
    private Boolean isChange;
    private List<EvaluationDocumentDetail> details;

    //quy trinh
    private String edpState;
    private Long processInstanceId;
    private Long evaluationDocumentProcessId;
}
