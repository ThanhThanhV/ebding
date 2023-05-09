package com.xdp.command;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.log4j.Log4j2;

import java.io.Serializable;
import java.math.BigDecimal;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Log4j2
public class BpApprovalVendorCommand implements Serializable {
    private String vendorCode;
    private String vendorName;
    private String rank;
    private String partCode;
    private Boolean negotiatingStatus;
    private Boolean approveStatus;
    private String workContent;
    private String executionTime;
    private String evaluationResult;
    private String techEvaluationStatus;
    private String negotiationPass;
    private BigDecimal quotationPrice;
}
