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
public class BudgetAdjustmentInfoDto {
    private String partCode;
//    Giá dự toán đã được phê duyệt
    private BigDecimal generalTotalAmount;
    private String generalTotalAmountInWord;
//  Giá dự toán điều chỉnh
    private BigDecimal adjustedEstimateAmount;
    private String adjustedEstimateAmountInWord;
//   Giá trị vượt dự toán
    private BigDecimal estimateBeyondAmount;
    private String estimateBeyondAmountInWord;
    private List<PartQuotationDto> partQuotationDtos;

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    @Log4j2
    public static class PrShortInfo {
        private String prNumber;
        private String divisionRefNo;
        private String costEstimateRefNo;
    }
}
