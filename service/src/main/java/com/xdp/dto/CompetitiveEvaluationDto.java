package com.xdp.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class CompetitiveEvaluationDto {

    private Long id;
    private String code;
    private String name;
    private String biddingPackageCode;
    private String biddingPackageName;
    private String state;

    // Danh sách NCC (vendorCode + vendorName)
    private List<VendorRef> vendors;

    // Bảng so sánh giá: mỗi row = 1 mã hàng, key thêm = vendorCode → price
    private List<Map<String, Object>> priceItems;

    // Bảng tiêu chí: mỗi row = loaiTieuChiDanhGia + map vendorCode→result
    private List<Map<String, Object>> criteriaResults;

    // Kết quả đánh giá tổng hợp: mỗi row = category + map vendorCode→value
    private List<Map<String, Object>> evaluationResults;

    // Kết quả lựa chọn NCC
    private List<SelectionItem> supplierSelectionItems;

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    public static class VendorRef {
        private String vendorCode;
        private String vendorName;
    }

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    public static class SelectionItem {
        private String maHangHoa;
        private String tenHangHoa;
        private BigDecimal soLuong;
        private String nhaCungCap;
    }
}
