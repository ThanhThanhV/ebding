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
    private BigDecimal tax;
    private List<VspItemCreateCommand> items;
    private BigDecimal packCost;
    private BigDecimal otherCost;
    private BigDecimal newPackCost;
    private BigDecimal newOtherCost;
    private String currencyUnit; // Đơn vị tiền tệ
    private Boolean reOffer; // Đơn vị tiền tệ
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
        private BigDecimal priceQuotation;
        private String producer;
        private BigDecimal pricePerUnitNew;
        private Long quantity;
        private BigDecimal newPricePerItem;
        private BigDecimal pricePerItem; // ~  đơn giá
        private BigDecimal newPricePerItemPortal; // ~  đơn giá mới (màn phía portal)
        private BigDecimal salePrice; // ~  giá giảm giá (màn phía portal)
        private BigDecimal tax; // ~ thuế
        private String note; // Ghi chú
        private String currencyUnit; // Đơn vị tiền tệ
        private BigDecimal quantityProducer;
        private BigDecimal packCost;
        private BigDecimal otherCost;
        private String partCode;
    }
}
