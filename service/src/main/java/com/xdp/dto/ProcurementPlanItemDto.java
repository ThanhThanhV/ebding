package com.xdp.dto;

import jakarta.persistence.Column;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ProcurementPlanItemDto {
    private Long id;
    private Long procurementPlanId;
    private Long itemTypeId;
    private BigDecimal total;
    private String target;
    private BigDecimal quantity;
    private BigDecimal quantity2;
    private BigDecimal quantity3;
    private Long itemId;
    private Long itemGroupId;
    private String description;
    private Long itemLevelId;
    private ItemDto item;
    private BigDecimal materialPrice;
    private BigDecimal unitPrice;
}
