package com.xdp.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.Instant;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ProcurementRequestDetailDto {
    private String departmentId;
    private String capitalSourceId; //nguồn vốn
    private String prCode;
    private String prName; //yêu cầu mua sắm
    private Instant approvalTime; // Thời gian phê duyệt
    private Instant usageTime; // Thời gian cần sử dụng
    private BigDecimal totalValue;
    private BigDecimal completed;
    private BigDecimal notCompleted;
    private String description;
    private String currencyCode;
    private String fundName;

    public ProcurementRequestDetailDto(String departmentId,
                                       String prCode,
                                       String prName,
                                       Instant usageTime,
                                       String description,
                                       String currencyCode,
                                       String fundName,
                                       BigDecimal totalValue) {
        this.departmentId = departmentId;
//        this.capitalSourceId = capitalSourceId;
        this.prCode = prCode;
        this.prName = prName;
        this.currencyCode = currencyCode;
        this.usageTime = usageTime;
        this.totalValue = totalValue;
        this.description = description;
        this.fundName = fundName;
    }
}
