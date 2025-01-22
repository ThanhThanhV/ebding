package com.xdp.repository;

import java.math.BigDecimal;

public interface ProcurementSummaryProjection {
    String getDepartment();
    Integer getYear();
    BigDecimal getTotalValue();
    BigDecimal getCompletedValue();
    BigDecimal getNotCompletedValue();
}