package com.xdp.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.Date;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ProcurementRequestDetailDto {
    private String departmentId;
    private String capitalSourceId; //nguồn vốn
    private String prCode;
    private String prName; //yêu cầu mua sắm
    private Date approvalTime; // Thời gian phê duyệt
    private Date usageTime; // Thời gian cần sử dụng
    private BigDecimal totalValue;
    private BigDecimal completed;
    private BigDecimal notCompleted;
    private String description;

    public ProcurementRequestDetailDto(String departmentId,
                                       String capitalSourceId,
                                       String prCode,
                                       String prName,
                                       Date usageTime,
                                       String description,
                                       Date approvalTime,
                                       BigDecimal totalValue) {
        this.departmentId = departmentId;
        this.capitalSourceId = capitalSourceId;
        this.prCode = prCode;
        this.prName = prName;
        this.approvalTime = approvalTime;
        this.usageTime = usageTime;
        this.totalValue = totalValue;
        this.description = description;
    }
}
