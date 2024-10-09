package com.xdp.dto;

import com.xdp.ebiddinglib.utils.enums.*;
import com.xdp.lib.utils.MessageContext;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.context.i18n.LocaleContextHolder;

import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.util.*;


@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Log4j2
public class PrInBiddingPackageDto {
    private String prNumber;
    private BigDecimal estimatedCost;
    private BigDecimal logisticCost;
    private BigDecimal contingencyCost;
    private String currency;
    private BigDecimal exchangeRate = BigDecimal.valueOf(1);
}
