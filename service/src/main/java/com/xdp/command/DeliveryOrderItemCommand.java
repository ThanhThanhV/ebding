package com.xdp.command;

import lombok.AccessLevel;
import lombok.Data;
import lombok.experimental.FieldDefaults;

import java.math.BigDecimal;

@Data
@FieldDefaults(level = AccessLevel.PRIVATE)
public class DeliveryOrderItemCommand {
    Long id;
    Long deliveryOrderId; // Id Phiếu giao nhận
    String itemCode;// sản phẩm
    String itemName;//Tên hàng hóa dịch vụ
    Integer requestQty;// Số lượng yêu cầu
    Integer actualQty;// Số lượng thực nhận
    String unitId;// Đơn vị tính
    Short itemStatus;// Tình trạng hàng hóa khi nhận
    Integer returnQuantity;// Số lượng trả
    String note;// Ghi chú
    BigDecimal unitPrice;///don gia
    BigDecimal tax;// thue
}
