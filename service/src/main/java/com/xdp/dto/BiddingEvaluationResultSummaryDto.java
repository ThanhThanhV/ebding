package com.xdp.dto;

import com.xdp.model.BiddingVendorEvaluation;
import com.xdp.utils.constant.Constants;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BiddingEvaluationResultSummaryDto {

    private Long id;
    private String biddingCode;
    private String evaluationMethod; // lowest_price, combined_technical_price
    private Integer technicalWeight; // Tỷ trọng kỹ thuật %
    private Integer financialWeight; // Tỷ trọng tài chính %
    private String notes;
    private String state;
    private Long processInstanceId;

    List<BiddingVendorEvaluation> evaluationsDetails;


    @Schema(description = "Workflow Config")
    @Builder.Default
    Map<String, Object> workflowConfig = new HashMap<>();

    public void buildConfigWorkflow() {
        if (workflowConfig == null) {
            workflowConfig = new HashMap<>();
        }
        workflowConfig.put("refApp", Constants.APPLICATION);
        workflowConfig.put("refEntity", Constants.Entity.bidding_evaluation_result_summary.getValue());
        workflowConfig.put("refType", Constants.Entity.bidding_evaluation_result_summary.getValue());
        workflowConfig.put("refId", getId());
    }
}
