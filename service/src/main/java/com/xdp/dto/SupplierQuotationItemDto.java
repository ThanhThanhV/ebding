package com.xdp.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class SupplierQuotationItemDto {

    private Long id;
    private String quotationCode;
    private Long biddingItemId;
    private String itemName;
    private String itemCode;
    private Long shoppingSectorId; // Lĩnh vực mua sắm theo mã hàng (đã lưu trên dòng, theo giá trị FE truyền)
    private String vendorItemCode;  // Mã hàng theo NCC (nhập tay)
    private String vendorItemSpec;  // Tên quy cách hàng hóa theo NCC (nhập tay)
    private String unit;
    private BigDecimal quantity;
    private BigDecimal salePrice;
    private String currencyCode;
    private String note;
    /** Mã YCMS của hàng gói (divisionRefNo) — Tạo PO lấy làm cột "Đơn hàng". */
    private String prCode;
    private Integer status;
}
