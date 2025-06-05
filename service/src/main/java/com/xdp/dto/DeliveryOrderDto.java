package com.xdp.dto;

import com.xdp.command.DeliveryOrderItemCommand;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.FieldDefaults;
import lombok.experimental.SuperBuilder;

import java.time.LocalDate;
import java.util.List;

@EqualsAndHashCode(callSuper = true)
@Data
@FieldDefaults(level = AccessLevel.PRIVATE)
@SuperBuilder
public class DeliveryOrderDto extends BaseDto{
    Long id;
    String code;
    //Mã đơn hàng tham chiếu
    Long poId; //Tham chiếu tới danh sách PO đã tạo trong hệ thống
    String referenceObjectType; // đổi tượng tham chếu
    String referenceObjectId; // bản ghi tham chiếu
    Long poSupplierId; // Id nhà cung cấp theo đơn hàng
    String poSupplierName;//Tên nhà cung cấp theo đơn hàng
    LocalDate expectedDeliveryDate;//Ngày dự kiến giao hàng
    String warehouse; // Kho lưu trữ
    Short deliveryOrderStatus;
    List<DeliveryOrderItemDto> deliveryOrderItems;
}
