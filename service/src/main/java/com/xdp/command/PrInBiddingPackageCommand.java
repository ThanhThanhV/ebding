package com.xdp.command;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.log4j.Log4j2;

import jakarta.validation.constraints.NotNull;
import java.io.Serializable;
import java.math.BigDecimal;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Log4j2
public class PrInBiddingPackageCommand implements Serializable {
    @NotNull
    private String prNumber;
    @NotNull
    private BigDecimal estimatedCost;
    private BigDecimal logisticCost;
    private BigDecimal contingencyCost;
    private String currency;
    private BigDecimal exchangeRate = BigDecimal.valueOf(1);
}
