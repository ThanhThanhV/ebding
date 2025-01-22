package com.xdp.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ProcurementRequestReportRequest {
    private List<String> departmentIds; // Danh sách phòng ban
    private Integer fromYear; // Năm bắt đầu
    private Integer toYear; // Năm kết thúc
}
