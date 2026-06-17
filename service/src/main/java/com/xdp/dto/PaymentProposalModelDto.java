package com.xdp.dto;

import com.xdp.utils.constant.Constants;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.time.Instant;
import java.util.HashMap;
import java.util.Map;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Slf4j
public class PaymentProposalModelDto {
    private Long id;
    private String state;
    private Long processInstanceId;
    private String request_code;
    private String request_name;
    private String reference_number;
    private String supplier_name;
    private String payment_terms;
    private Instant due_date_base;
    private Instant due_date;
    private String currency_code;
    private Double exchange_rate;
    private String description;
    private int term;

    private String createBy;
    private String updateBy;

    @Schema(description = "Workflow Config")
    @Builder.Default
    Map<String, Object> workflowConfig = new HashMap<>();

    public void buildConfigWorkflow() {
        if (workflowConfig == null) {
            workflowConfig = new HashMap<>();
        }
        workflowConfig.put("refApp", Constants.APPLICATION);
        workflowConfig.put("refEntity", Constants.Entity.payment_proposal_request.getValue());
        workflowConfig.put("refType", Constants.Entity.payment_proposal_request.getValue());
        workflowConfig.put("refId", getId());
    }
}
