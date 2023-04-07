package com.xdp.command;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.log4j.Log4j2;

import javax.validation.constraints.NotBlank;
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
    private Long tax;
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
        private Long priceQuotation;
        private String producer;
        private Long pricePerItem;
        private Long tax;
        private BigDecimal pricePerUnitNew;
        private Long quantity;
        private BigDecimal newPricePerItem;
    }
}
