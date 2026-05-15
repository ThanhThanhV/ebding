package com.xdp.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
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

    // Each row: itemCode, itemName, referencePrice, <vendorCode> → price
    private List<Map<String, Object>> priceItems;

    // Each row: criteriaType, <vendorCode> → result
    private List<Map<String, Object>> criteriaResults;

    // Each row: category, <vendorCode> → value
    private List<Map<String, Object>> evaluationResults;

    private List<SelectionItem> supplierSelectionItems;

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
