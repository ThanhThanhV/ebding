package com.xdp.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.math.BigDecimal;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Slf4j
public class VendorFinancialDataDto {
    private Long id;

    // Doanh thu
    private BigDecimal revenueLastTwoYear; // Doanh thu T-2
    private BigDecimal revenueLastYear; // Doanh thu T-1
    private BigDecimal revenueRecent;  // Doanh thu T

    private BigDecimal netProfitLastTwoYear; // Lợi nhuận sau thuế T-2
    private BigDecimal netProfitLastYear; // Lợi nhuận sau thuế T-1
    private BigDecimal netProfitRecent;  // Lợi nhuận sau thuế T


    private Long vendorPrequalificationFormId;
}
