package com.xdp.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class BudgetReportRequest {
    @NotNull(message = "Department id is required")
    private String departmentId;

    @NotNull(message = "Year is required")
    private Integer year;
}

