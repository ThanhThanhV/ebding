package com.xdp.command;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.log4j.Log4j2;

import java.io.Serializable;
import java.math.BigDecimal;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Log4j2
public class PRItemCreateCommand implements Serializable {
    private String materialCode;
    private String materialName;
    private String partNumber;
    private String manufacturer;
    private String specifications;
    private Integer quantity;
    private String unit;
    private BigDecimal valuationPrice;
    private String currencyCode;
    private BigDecimal taxAmount;
    private BigDecimal totalAmount;
    private String equivalentManufacturer;
    private String purpose;
    private String remark;
    private BigDecimal pricePerUnit;
    private BigDecimal preTaxAmount;
    private Integer perUnit;
    private String itemNumber;
}
