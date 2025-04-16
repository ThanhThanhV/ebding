package com.xdp.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

import java.util.List;

@Data
@SuperBuilder
@AllArgsConstructor
@NoArgsConstructor
public class PriceStandardDetailRequestDto {
    //    private Long priceStandardId; //
//    private BigDecimal currentPrice; // "Đơn giá tại thời điểm tính"
//    private BigDecimal priceDifference; // "Chênh lệch với đơn giá trước"
//    private String convertUnitId; // đơn vị tính
//    private Long itemId; // loại hàng hóa
//    private Long itemGroupId; // nhóm hàng hóa
    private List<String> itemsCode;

}