package com.xdp.command;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import jakarta.validation.constraints.NotNull;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.Instant;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Slf4j
public class RfqItemCreateCommand implements Serializable {
    private String materialCode;
    private String materialName;
    private String description;
    private Instant manufactureDate;
    private String unit;
    private BigDecimal quantity;
    private BigDecimal netPrice;


    //    @NotNull(message = "pr_number_not_null")
    private String prNumber;
    private String rfqNumber;
//    @NotNull(message = "rfq_item_number_not_null")
    private String itemNumber;
    //    number item line of pr in rfq
    private Integer prItemNumber;
    //   short text
    private String name;
    //   long text
    private String remark;
    private Instant plannedDeliveryTime;
    private BigDecimal perUnit;
    //    currency
    private String currencyCode;
    private BigDecimal otherCost;
    private BigDecimal netTotalAmount;
    private BigDecimal totalAmount;
    private String totalAmountInWord;
    private String serialNumber;
    private String oem;
    private String biddingPackageId;
    private String biddingPackageCode;
}
