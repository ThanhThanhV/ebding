package com.xdp.dto;

import lombok.Builder;
import lombok.Data;

import java.util.List;

@Data
@Builder
public class ProcurementRequestReportResponse {
    private String departmentId; // Id phòng ban
    private List<YearReport> years; // Danh sách báo cáo theo năm
}