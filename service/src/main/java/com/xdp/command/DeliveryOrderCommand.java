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
    String vendorCode; // code nhà cung cấp theo đơn hàng
    String vendorName;//Tên nhà cung cấp theo đơn hàng
    LocalDate expectedDeliveryDate;//Ngày dự kiến giao hàng
    String warehouse; // Kho lưu trữ
    Short deliveryOrderStatus;
    List<DeliveryOrderItemCommand> deliveryOrderItems;
}
