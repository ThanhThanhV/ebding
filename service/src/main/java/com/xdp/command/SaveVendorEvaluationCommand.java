package com.xdp.command;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.util.Map;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class SaveVendorEvaluationCommand {

    @NotNull(message = "Bidding document ID is required")
    private Long biddingDocumentId;

    @NotNull(message = "Bidding package code is required")
    private String biddingCode;

    @NotNull(message = "Evaluation method is required")
    private String evaluationMethod; // lowest_price, combined_technical_price

    private Integer technicalWeight; // Tỷ trọng kỹ thuật %
    private Integer financialWeight; // Tỷ trọng tài chính %

    // Map<vendorCode, VendorEvaluationData>
    private Map<String, VendorEvaluationData> evaluationData;

    private String notes;

    private Long id;

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class VendorEvaluationData {
        private Long id;
        private Boolean eligibilityResult;    // bd_eligibility_criteria
        private Boolean technicalResult;      // bd_technical_criteria
        private BigDecimal totalPrice;        // bd_total_price
        private BigDecimal totalScore;        // bd_score (number)
        private String totalScoreText;        // bd_score (text như "Không áp dụng")
        private Integer vendorRanking;        // bd_rank
    }
}