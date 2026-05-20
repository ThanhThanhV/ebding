package com.xdp.command;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AccessLevel;
import lombok.Data;
import lombok.experimental.FieldDefaults;

import java.time.Instant;
import java.util.List;

@Data
@FieldDefaults(level = AccessLevel.PRIVATE)
public class DeliveryOrderCommand {
    Long id;
    String code;
    String referenceObjectType; // đổi tượng tham chếu
    Long referenceObjectId; // bản ghi tham chiếu
    String vendorCode; // code nhà cung cấp theo đơn hàng
    String vendorName;//Tên nhà cung cấp theo đơn hàng
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd HH:mm:ss")
    Instant expectedDeliveryDate;//Ngày dự kiến giao hàng
    String warehouse; // Kho lưu trữ
    String state; //
    Long processInstanceId;
    String biddingPackageId; //
    Short deliveryOrderStatus;
    List<DeliveryOrderItemCommand> deliveryOrderItems;
}
