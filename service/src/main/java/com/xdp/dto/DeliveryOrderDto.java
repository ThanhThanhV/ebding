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
    Long poSupplierId; // Id nhà cung cấp theo đơn hàng
    String poSupplierName;//Tên nhà cung cấp theo đơn hàng
    LocalDate expectedDeliveryDate;//Ngày dự kiến giao hàng
    String deliveryPoint;//Địa điểm giao hàng
    Short deliveryMethod;//Hình thức vận chuyển: Nội bộ (Internal) /Nhà cung cấp (Supplier) /Bên thứ 3 (Third party)
    // Nếu là Nội bộ hoặc Nhà cung cấp --> null
    // Nếu là Bên thứ 3, chọn trong danh sách các đơn vị vận chuyển
    Long deliveryCompanyId; // Id Đơn vị vận chuyển
    String shipper; // nguời giao
    String recipient;// nguời  nhận
    String warehouse; // Kho lưu trữ
    Short deliveryOrderStatus;
    List<DeliveryOrderItemDto> deliveryOrderItems;
}
