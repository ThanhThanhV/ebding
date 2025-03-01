package com.xdp.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.log4j.Log4j2;

import java.math.BigDecimal;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Log4j2
public class VendorFinancialDataDto {
    private Long id;

    // Doanh thu
    private BigDecimal lastTwoYear; // Doanh thu T-2
    private BigDecimal lastYear; // Doanh thu T-1
    private BigDecimal recent;  // Doanh thu T

    private String type;

    private Long vendorPrequalificationFormId;
}
