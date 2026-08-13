package com.xdp.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProcurementRequestPoSummaryDto {
    private String prCode;
    private Integer totalPurchaseOrder;
    private BigDecimal totalQuantity;
    private BigDecimal totalAmount;
    private List<PurchaseOrderOfPrDto> purchaseOrders;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class PurchaseOrderOfPrDto {
        private Long purchaseOrderId;
        private String purchaseOrderCode;
        private String purchaseOrderName;
        private Instant orderDate;
        private String state;
        private String vendorCode;
        private String currencyCode;
        private List<PurchaseOrderDetailOfPrDto>  purchaseOrderDetails;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class PurchaseOrderDetailOfPrDto {
        private String itemCode;
        private BigDecimal quantity;
        private BigDecimal totalAmount;
        private String currencyCode;
    }
}
