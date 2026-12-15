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
    Long shoppingSectorId; // Lĩnh vực mua sắm theo mã hàng (đã lưu trên dòng, theo giá trị FE truyền)
    String itemName;//Tên hàng hóa dịch vụ
    Integer requestQty;// Số lượng yêu cầu
    Integer actualQty;// Số lượng thực nhận
    String unitCode;// Đơn vị tính
    String note;// Ghi chú
    String origin;
    String prCode;
}
