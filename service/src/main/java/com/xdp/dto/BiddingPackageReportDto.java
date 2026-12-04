package com.xdp.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class BiddingPackageReportDto {
    private String id;
    private String code;
    private String name;
    private String biddingType;
    private String fundResource;
    private String currencyCode;
    private List<PrRef> prs;
    // Tổng item_total (không thuế, không quy đổi tiền tệ) của các PR tìm thấy
    private BigDecimal totalAmount;

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class PrRef {
        // null khi mã không có ProcurementRequest tương ứng (vd mã SAP)
        private Long id;
        private String prCode;
        private String requestUnitId;
    }
}
