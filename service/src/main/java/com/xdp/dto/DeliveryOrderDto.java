package com.xdp.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AccessLevel;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.FieldDefaults;
import lombok.experimental.SuperBuilder;

import java.time.Instant;
import java.util.List;

@EqualsAndHashCode(callSuper = true)
@Data
@FieldDefaults(level = AccessLevel.PRIVATE)
@SuperBuilder
public class DeliveryOrderDto extends BaseDto {
    Long id;
    String code;
    //Mã đơn hàng tham chiếu
    Long poId; //Tham chiếu tới danh sách PO đã tạo trong hệ thống
    String referenceObjectType; // đổi tượng tham chếu
    Long referenceObjectId; // bản ghi tham chiếu
    String vendorCode; // Id nhà cung cấp theo đơn hàng
    String vendorName;//Tên nhà cung cấp theo đơn hàng
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd HH:mm:ss")
    Instant expectedDeliveryDate;//Ngày dự kiến giao hàng
    String warehouse; // Kho lưu trữ
    String state;
    Long processInstanceId;
    String biddingPackageId; // Id gói thầu
    Short deliveryOrderStatus;
    List<DeliveryOrderItemDto> deliveryOrderItems;
}
