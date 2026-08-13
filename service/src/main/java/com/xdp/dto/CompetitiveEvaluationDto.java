package com.xdp.dto;

import com.xdp.utils.constant.Constants;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class CompetitiveEvaluationDto {

    private Long id;
    private String code;
    private String name;
    private String biddingPackageCode;
    private String biddingPackageName;
    private String state;
    private Long processInstanceId;
    private String description;
    private BigDecimal unitPrice;
    private BigDecimal totalPrice;

    private List<VendorRef> vendors;

    // Each row: step (1..3 - vòng đánh giá), itemCode, itemName, referencePrice, <vendorCode> → price
    private List<Map<String, Object>> priceItems;

    // Each row: step (1..3 - vòng đánh giá), criteriaType, <vendorCode> → result
    private List<Map<String, Object>> criteriaResults;

    // Each row: step (1..3 - vòng đánh giá), category, <vendorCode> → value
    private List<Map<String, Object>> evaluationResults;

    // Each item carries its own step (1..3 - vòng đánh giá)
    private List<SelectionItem> supplierSelectionItems;

    @Schema(description = "Workflow Config")
    @Builder.Default
    Map<String, Object> workflowConfig = new HashMap<>();

    public void buildConfigWorkflow() {
        if (workflowConfig == null) {
            workflowConfig = new HashMap<>();
        }
        workflowConfig.put("refApp", Constants.APPLICATION);
        workflowConfig.put("refEntity", Constants.Entity.competitive_evaluation.getValue());
        workflowConfig.put("refType", Constants.Entity.competitive_evaluation.getValue());
        workflowConfig.put("refId", getId());
    }

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    public static class VendorRef {
        private String vendorCode;
        private String vendorName;
    }

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    public static class SelectionItem {
        private Integer step;
        private String itemCode;
        private String itemName;
        private BigDecimal quantity;
        private String selectedVendorCode;
        private String description;
        private BigDecimal unitPrice;
        private BigDecimal totalPrice;
        private String biddingPackageCode;
        private String itemCodeReplace;
        private String itemNameReplace;
    }
}
