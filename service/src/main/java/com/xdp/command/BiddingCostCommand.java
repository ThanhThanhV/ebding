package com.xdp.command;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import jakarta.validation.constraints.NotNull;
import java.io.Serializable;
import java.math.BigDecimal;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Slf4j
public class BiddingCostCommand implements Serializable {
    private String id;
    @NotNull
    private String refId;
    @NotNull
    private String refType;
    private String biddingPackageCode;
    private String type; // LOGISTIC_COST, contingencyCost=CONTINGENCY_COST, ESTIMATION_COST --> BiddingCostTypeEnum
    @NotNull
    private BigDecimal price;
    private String currency;
    private BigDecimal exchangeRate = BigDecimal.valueOf(1);
}
