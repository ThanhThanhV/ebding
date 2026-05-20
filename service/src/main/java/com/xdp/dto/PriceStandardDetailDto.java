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
public class PriceStandardDetailDto {
    private Long id;
    private Long companyId;
    private Integer status;
    private String createBy;
    private Instant createDate;
    private String updateBy;
    private Instant modifiedDate;
    private String currencyId;

    private Long priceStandardId; //
    private BigDecimal currentPrice; // "Đơn giá tại thời điểm tính"
    private BigDecimal priceDifference; // "Chênh lệch với đơn giá trước"
    private String convertUnitId; // đơn vị tính
    private Long itemId; // loại hàng hóa
    private Long itemGroupId; // nhóm hàng hóa
    private String itemCode; // mã hàng hóa

}