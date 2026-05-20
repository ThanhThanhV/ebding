package com.xdp.command;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.Instant;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class PriceBankUpdateCommand {
    @NotNull(message = "ID không được để trống")
    private Long id;

    @NotNull(message = "Nguồn giá không được để trống")
    private Integer priceSource;              // Nguồn giá (enum dạng String)

//    @NotBlank(message = "Nhà cung cấp không được để trống")
    private String vendorId;                 // Nhà cung cấp

    @NotNull(message = "Hàng hóa dịch vụ không được để trống")
    private Long itemId;                   // Hàng hóa dịch vụ

    @NotBlank(message = "Đơn vị tính không được để trống")
    private String unitId;                   // Đơn vị tính

//    @NotNull(message = "Đơn giá không được để trống")
    @DecimalMin(value = "0.0", inclusive = true, message = "Đơn giá phải lớn hơn hoặc bằng 0")
    @Digits(integer = 14, fraction = 4, message = "Đơn giá không hợp lệ, tối đa 14 chữ số phần nguyên và 4 chữ số phần thập phân")
    private BigDecimal unitPrice;            // Đơn giá

    @NotBlank(message = "Loại tiền tệ không được để trống")
    private String currencyId;               // Loại tiền tệ

    @Digits(integer = 3, fraction = 2, message = "Thuế suất không hợp lệ, tối đa 3 chữ số phần nguyên và 2 chữ số phần thập phân")
    private BigDecimal taxRate;              // Thuế suất (%)

    private String biddingPackageId;         // Gói thầu liên quan

    private Long contractId;               // Hợp đồng liên quan

    @NotNull(message = "Ngày hiệu lực không được để trống")
    private Instant effectiveDate;              // Mốc thời gian

    private String notes;                    // Ghi chú

    private Boolean isActive = true;         // Sử dụng
    private BigDecimal materialPrice; // Đơn giá vật tư
    private BigDecimal materialTaxRate; // Thuế suất vật tư %

    private BigDecimal servicePrice; // Đơn giá thi công/dịch vụ
    private BigDecimal serviceTaxRate; // Thuế suất thi công/dịch vụ %
    private Long subCode;
}