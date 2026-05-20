package com.xdp.dto;

import com.xdp.model.BiddingPackageItem;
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
public class VspPartDto {
    private String id;
    private String partCode;
    private String vendorSelectionPlanId;
    private BigDecimal generalNetPrice;
    private BigDecimal generalTaxAmount;
    private BigDecimal generalTotalAmount;
    private BigDecimal finalTotalAmount;
    private String generalTotalAmountInWord;
    private String finalTotalAmountInWord;
    private List<BiddingPackageItem> items;
}
