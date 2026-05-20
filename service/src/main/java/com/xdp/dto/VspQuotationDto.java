package com.xdp.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.math.BigDecimal;
import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Slf4j
public class VspQuotationDto {
    private String prNumbers;
    private String biddingPackageCode;
    private List<VspPartDto> vspParts;
    private List<VspPartQuotation> vspPartQuotations;

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    @Slf4j
    public static class VspPartQuotation {
        private String id;
        private String partCode;
        private String vendorCode;
        private String vendorName;
        private BigDecimal totalPrice;
        private BigDecimal adjustedEstimatePrice;
        private String adjustedEstimatePriceInWord;
        private BigDecimal overestimatedPrice;
        private String overestimatedPriceInWord;
        private Boolean isNegotiate;
    }
}
