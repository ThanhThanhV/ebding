package com.xdp.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

import java.math.BigDecimal;
import java.time.Instant;

@Data
@SuperBuilder
@AllArgsConstructor
@NoArgsConstructor
public class PriceBankDto {
    private Long id;
    private Long companyId;
    private Integer status;
    private String createBy;
    private Instant createDate;
    private String updateBy;
    private Instant modifiedDate;
    private Long version;

    private Integer priceSource;              // Nguồn giá
    private String vendorId;                 // Nhà cung cấp
    private Long itemId;                   // Hàng hóa dịch vụ
    private String unitId;                   // Đơn vị tính
    private BigDecimal unitPrice;            // Đơn giá
    private String currencyId;               // Loại tiền tệ
    private BigDecimal taxRate;              // Thuế suất (%)
    private String biddingPackageId;         // Gói thầu liên quan
    private Long contractId;               // Hợp đồng liên quan
    private Instant effectiveDate;              // Mốc thời gian
    private String notes;                    // Ghi chú
    private Boolean isActive = true;         // Sử dụng

    private BigDecimal materialPrice; // Đơn giá vật tư
    private BigDecimal materialTaxRate; // Thuế suất vật tư %

    private BigDecimal servicePrice; // Đơn giá thi công/dịch vụ
    private BigDecimal serviceTaxRate; // Thuế suất thi công/dịch vụ %
    private Long subCode;
    private String zone;
    private String itemCode;
    private String sourceType; // chứng từ nguồn khi hệ thống tự đẩy giá (PriceBank.SOURCE_*); null = nhập tay/import
    private String sourceRef;  // mã chứng từ nguồn
}