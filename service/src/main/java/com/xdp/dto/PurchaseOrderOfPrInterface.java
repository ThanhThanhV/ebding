package com.xdp.dto;

import java.math.BigDecimal;
import java.time.Instant;

public interface PurchaseOrderOfPrInterface {
    Long getPurchaseOrderId();

    String getPurchaseOrderCode();

    String getPurchaseOrderName();

    Instant getOrderDate();

    String getState();

    String getVendorCode();

    String getItemCode();

    String getCurrencyCode();

    BigDecimal getQuantity();

    BigDecimal getTotalAmount();
}
