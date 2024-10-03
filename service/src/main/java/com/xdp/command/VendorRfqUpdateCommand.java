package com.xdp.command;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.log4j.Log4j2;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Log4j2
public class VendorRfqUpdateCommand implements Serializable {
    @NotBlank(message = "vendor_not_null")
    private String vendor;
    private BigDecimal netTotalCost;
    private BigDecimal otherCost;
    private BigDecimal totalAmount;
    private String totalAmountInWord;
    private List<VendorRfqItemUpdateCommand> rfqItems;
    private String currencyCode;
    private BigDecimal vatPercent;
    private BigDecimal vatAmount;
    private String otherCostRemark;

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class VendorRfqItemUpdateCommand implements Serializable {
        @NotBlank(message = "rfq_item_number_not_null")
        private String itemNumber;
        @NotNull(message = "net_price_not_null")
        private BigDecimal netPrice;
        @NotNull(message = "net_total_amount_not_null")
        private BigDecimal netTotalAmount;
        private String taxPercent;
        private String plannedDeliveryTime;
        private String remark;
    }
}
