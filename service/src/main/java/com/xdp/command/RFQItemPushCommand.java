package com.xdp.command;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.Instant;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Slf4j
public class RFQItemPushCommand implements Serializable {
    private String prNumber;
    private String rfqNumber;
    private String itemNumber;
    //    number item line of pr in rfq
    private Integer prItemNumber;
    private String materialCode;
    //   short text
    private String name;
    //   long text
    private String description;
    private String remark;
    private Instant plannedDeliveryTime;
    private BigDecimal quantity;
    private String unit;
    private BigDecimal netPrice;
    private Integer perUnit;
    //    currency
    private String currencyCode;
    private BigDecimal netTotalAmount;
    private String serialNumber;
    private String oem;
}
