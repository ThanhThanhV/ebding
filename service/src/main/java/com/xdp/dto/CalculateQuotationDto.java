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
public class CalculateQuotationDto {
    private String biddingCode;
    private String vendorId;
    private String partCode;
    private BigDecimal packCost;
    private BigDecimal otherCost;
    private BigDecimal totalPriceNotVAT; //tiền chưa gồm VAT
    private BigDecimal totalVAT; // tiền VAT
    private BigDecimal salePrice; // tiền VAT
    private BigDecimal totalPriceVAT; // bao gồm: tiền chưa gồm VAT + tiền VAT + các chi phí khác

}
