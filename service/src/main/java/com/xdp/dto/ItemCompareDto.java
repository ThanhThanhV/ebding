package com.xdp.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ItemCompareDto {
    private Long itemId;
    private String itemCode;
    private String itemName;
    private BigDecimal quantity;

    private List<VendorPriceDto> vendorPrices;

    private String bestVendor;
    private BigDecimal bestPrice;
}
