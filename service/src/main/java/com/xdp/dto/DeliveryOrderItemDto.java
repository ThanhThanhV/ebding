package com.xdp.dto;

import lombok.AccessLevel;
import lombok.Builder;
import lombok.Data;
import lombok.experimental.FieldDefaults;

import java.math.BigDecimal;

@Data
@Builder
@FieldDefaults(level = AccessLevel.PRIVATE)
public class DeliveryOrderItemDto {
    Long id;
    Long deliveryOrderId; // Id Phiếu giao nhận
    String itemCode;// Id sản phẩm
    String itemName;//Tên hàng hóa dịch vụ
    Integer requestQty;// Số lượng yêu cầu
    Integer actualQty;// Số lượng thực nhận
    String unitId;// Đơn vị tính
    Short itemStatus;// Tình trạng hàng hóa khi nhận
    Integer returnQuantity;// Số lượng trả
    String note;// Ghi chú
    BigDecimal unitPrice;
    BigDecimal tax;
}
