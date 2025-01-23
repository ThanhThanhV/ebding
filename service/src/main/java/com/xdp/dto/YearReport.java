package com.xdp.dto;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;

@Data
@Builder
public class YearReport {
    private Integer year; // Năm 
    private BigDecimal totalValue; // Tổng giá trị
    private BigDecimal completed; // Đã thực hiện
    private BigDecimal notCompleted; // Chưa thực hiện
}
