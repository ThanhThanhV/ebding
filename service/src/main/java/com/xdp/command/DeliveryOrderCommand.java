package com.xdp.command;

import lombok.AccessLevel;
import lombok.Data;
import lombok.experimental.FieldDefaults;

import java.time.LocalDate;
import java.util.List;

@Data
@FieldDefaults(level = AccessLevel.PRIVATE)
public class DeliveryOrderCommand {
    Long id;
    String code;
    String referenceObjectType; // đổi tượng tham chếu
    String referenceObjectId; // bản ghi tham chiếu
    Long poSupplierId; // Id nhà cung cấp theo đơn hàng
    String poSupplierName;//Tên nhà cung cấp theo đơn hàng
    LocalDate expectedDeliveryDate;//Ngày dự kiến giao hàng
    String warehouse; // Kho lưu trữ
    Short deliveryOrderStatus;
    List<DeliveryOrderItemCommand> deliveryOrderItems;
}
