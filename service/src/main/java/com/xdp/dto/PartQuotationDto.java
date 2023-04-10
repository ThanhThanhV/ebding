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
public class PartQuotationDto {
    private String id;
    private String partCode;
    private String vendorCode;
    private String vendorName;
    private BigDecimal totalPrice;
}
