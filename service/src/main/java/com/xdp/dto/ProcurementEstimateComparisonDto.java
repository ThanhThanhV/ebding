package com.xdp.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.Instant;

/**
 * Một dòng báo cáo so sánh giá trị dự toán và thực tế theo yêu cầu mua sắm (YCMS).
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProcurementEstimateComparisonDto {
    private Long id;
    private String prCode;
    private String prName;
    private String requestUnitId; // phòng ban/trung tâm đề xuất
    private Instant receivingDate; // thời gian dự kiến cần sử dụng
    private String currencyCode;
    private String prState;

    // Dự toán ban đầu: tổng thành tiền (gồm thuế) các dòng hàng của YCMS đã phê duyệt
    private BigDecimal originalEstimate;
    // Dự toán điều chỉnh: tổng giá trị dự toán các dòng hàng của YCMS trong gói thầu (chưa hủy); null nếu chưa vào gói
    private BigDecimal adjustedEstimate;
    // Giá trị trúng thầu: phần của YCMS trong "Giá đã chào bao gồm VAT" các phần trúng thầu (biên bản đàm phán); null nếu chưa có
    private BigDecimal winningValue;
    // Giá trị thực tế: tổng giá trị PO đã phê duyệt của YCMS; 0 nếu chưa phát sinh
    private BigDecimal actualValue;
    // true khi YCMS chưa hoàn thành: giá trị thực tế là tạm tính
    private Boolean provisional;

    private BigDecimal difference; // thực tế - dự toán ban đầu
    private BigDecimal differenceRate; // % chênh lệch; null khi dự toán ban đầu = 0
    private String compareResult; // OVER / SAVING / EQUAL
    private String executionState; // COMPLETED / IN_PROGRESS / NOT_STARTED
}
