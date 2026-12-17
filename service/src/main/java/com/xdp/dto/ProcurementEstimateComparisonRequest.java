package com.xdp.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.List;

/**
 * Bộ lọc báo cáo so sánh giá trị dự toán và thực tế theo yêu cầu mua sắm.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProcurementEstimateComparisonRequest {
    private String query; // mã hoặc tên YCMS
    private List<String> departmentIds; // phòng ban/trung tâm đề xuất (requestUnitId)
    private Instant fromDate; // ngày tạo YCMS từ
    private Instant toDate; // ngày tạo YCMS đến
    private List<String> executionStates; // COMPLETED / IN_PROGRESS / NOT_STARTED
    private List<String> compareResults; // OVER / SAVING / EQUAL
    private Integer page; // từ 0
    private Integer size; // null hoặc <= 0: lấy toàn bộ (xuất Excel)
}
