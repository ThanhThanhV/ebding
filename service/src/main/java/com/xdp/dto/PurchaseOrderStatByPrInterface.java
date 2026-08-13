package com.xdp.dto;

import java.math.BigDecimal;

public interface PurchaseOrderStatByPrInterface {
    String getPrCode();

    Long getTotalPurchaseOrder();

    BigDecimal getTotalQuantity();

    BigDecimal getTotalAmount();
}
