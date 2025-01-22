package com.xdp.repository;

import java.math.BigDecimal;

public interface BudgetReportProjection {
    String getAccountId();
    Integer getMonth();
    String getQuarter();
    Integer getYear();
    BigDecimal getTotalAmount();
}


