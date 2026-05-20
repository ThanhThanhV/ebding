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
public class InvoiceItemListDto {
    private String purchaseOrderItemCode;
    private String name;
    private Integer quantity;
    private BigDecimal itemPrice;
    private BigDecimal taxPercent;
    private String unit;
    private Long refId;
}
