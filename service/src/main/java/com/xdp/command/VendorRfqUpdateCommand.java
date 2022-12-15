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
public class VendorRfqUpdateCommand implements Serializable {
    @NotBlank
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
        @NotBlank
        private String itemNumber;
        @NotNull
        private BigDecimal netPrice;
        @NotNull
        private BigDecimal netTotalAmount;
        @NotNull
        private String plannedDeliveryTime;
        private String remark;
    }
}
