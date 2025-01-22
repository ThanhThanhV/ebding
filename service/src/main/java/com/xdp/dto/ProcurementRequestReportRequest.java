package com.xdp.dto;

import lombok.Builder;
import lombok.Data;

import java.util.List;

@Data
@Builder
public class ProcurementRequestReportRequest {
    private List<String> departmentIds; // Danh sách phòng ban
    private Integer fromYear; // Năm bắt đầu
    private Integer toYear; // Năm kết thúc
}
