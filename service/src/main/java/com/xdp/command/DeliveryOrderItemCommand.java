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
    Long shoppingSectorId; // Lĩnh vực mua sắm FE truyền theo dòng hàng (lưu nguyên, BE không tra MD)
    String itemName;//Tên hàng hóa dịch vụ
    Integer requestQty;// Số lượng yêu cầu
    Integer actualQty;// Số lượng thực nhận
    String unitCode;// Đơn vị tính
    String note;// Ghi chú
    String origin; // xuất xứ
    String prCode;
}
