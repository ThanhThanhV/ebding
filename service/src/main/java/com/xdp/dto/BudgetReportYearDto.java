package com.xdp.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.Map;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class BudgetReportYearDto {
    private String year; //Thời gian: theo năm, theo quý, theo tháng
    private String plannedBudget;
    private BigDecimal usedAmount;
    private BigDecimal remainingAmount;
}
