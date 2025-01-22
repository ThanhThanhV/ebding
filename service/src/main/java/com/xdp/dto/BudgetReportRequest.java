package com.xdp.dto;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BudgetReportRequest {
    @NotNull(message = "Department id is required")
    private String departmentId;

    @NotNull(message = "Year is required")
    private Integer year;
}

