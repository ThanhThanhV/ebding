package com.xdp.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class VendorPriceDto {
    private String vendorId;
    private BigDecimal unitPrice;
    private BigDecimal totalPrice;
}
