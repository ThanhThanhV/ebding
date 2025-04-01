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
public class ProcurementRequestItemDto {
    private String itemName;
    private String itemCode;
    @Column
    private String itemUnit;
    @Column
    private String itemSpec;
    @Column
    private BigDecimal itemQuantity;
    @Column
    private BigDecimal itemTotal;
}
