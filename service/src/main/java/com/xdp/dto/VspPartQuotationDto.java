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
public class VspPartQuotationDto {
    private String id;
    private String partCode;
    private String vendorSelectionPlanId;
    private BigDecimal generalNetPrice;
    private BigDecimal generalTaxAmount;
    private BigDecimal generalTotalAmount;
    private BigDecimal generalPreAmount;
    private BigDecimal packCost;
    private BigDecimal otherCost;
    private Boolean reOffer;
    private String needHandle;
    private String vendorCode;
    private String vendorName;
    private String rank;
    private Boolean confirmed;
    private List<BiddingPackageItemQuotationDto> items;
}
