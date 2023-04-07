package com.xdp.command;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.log4j.Log4j2;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Log4j2
public class VspPartCreateCommand implements Serializable {
    @NotBlank
    private String partCode;
    private BigDecimal generalNetPrice;
    private BigDecimal generalTaxAmount;
    private BigDecimal generalTotalAmount;
    private BigDecimal tax;
    private List<VspItemCreateCommand> items;

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    @Log4j2
    public static class VspItemCreateCommand implements Serializable {
        @NotBlank
        private String id;
        @NotBlank
        private String materialCode;
        private String itemNumber;
        private String vendorName;
        @NotNull
        private BigDecimal priceQuotation;
        private String producer;
        @NotNull
        private BigDecimal pricePerItem;
        @NotNull
        private BigDecimal tax;
        @NotNull
        private BigDecimal pricePerUnitNew;
        @NotNull
        private Long quantity;
        @NotNull
        private BigDecimal newPricePerItem;
    }
}
