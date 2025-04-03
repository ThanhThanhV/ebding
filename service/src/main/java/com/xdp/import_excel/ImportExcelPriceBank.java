package com.xdp.import_excel;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.log4j.Log4j2;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Log4j2
public class ImportExcelPriceBank {
    private Integer priceSource;              // Nguồn giá
    private String vendorCode;                 // Nhà cung cấp
    private String itemCode;                   // Hàng hóa dịch vụ
    private String unitCode;                   // Đơn vị tính
    private BigDecimal unitPrice;            // Đơn giá
    private String currencyCode;               // Loại tiền tệ
    private BigDecimal taxRate;              // Thuế suất (%)
    private String biddingPackageId;         // Gói thầu liên quan
    private Long contractId;               // Hợp đồng liên quan
    private Date effectiveDate;              // Mốc thời gian
    private String notes;                    // Ghi chú
    private Boolean isActive;         // Sử dụng

    private BigDecimal materialPrice; // Đơn giá vật tư
    private BigDecimal materialTaxRate; // Thuế suất vật tư %

    private BigDecimal servicePrice; // Đơn giá thi công/dịch vụ
    private BigDecimal serviceTaxRate; // Thuế suất thi công/dịch vụ %
    private String zone; //Vùng
    private String subCode;

    List<String> fieldErrors;
    List<String> errorMessages;
}
