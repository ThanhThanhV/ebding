package com.xdp.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

/**
 * Kết quả báo cáo so sánh dự toán và thực tế: một trang dòng YCMS + số tổng hợp trên toàn bộ kết quả lọc.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProcurementEstimateComparisonPageDto {
    private List<ProcurementEstimateComparisonDto> content;
    private long total;
    private int page;
    private int pageSize;

    // Khoảng ngày thực tế đã lọc (mặc định cả năm hiện tại khi không truyền)
    private Instant fromDate;
    private Instant toDate;

    // Tổng hợp trên toàn bộ kết quả, không theo trang
    private BigDecimal totalOriginal;
    private BigDecimal totalAdjusted; // null khi không YCMS nào có dự toán điều chỉnh
    private BigDecimal totalWinning; // null khi không YCMS nào có giá trị trúng thầu
    private BigDecimal totalActual;
    private BigDecimal totalDifference;
    private BigDecimal totalRate; // % chênh lệch; null khi tổng dự toán ban đầu = 0
    private Boolean hasProvisional; // có giá trị thực tế tạm tính
    private long savingCount;
    private long overCount;
    private long equalCount;
    private List<String> currencyCodes;
}
