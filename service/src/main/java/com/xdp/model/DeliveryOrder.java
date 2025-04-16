package com.xdp.model;

import com.xdp.command.DeliveryOrderCommand;
import com.xdp.dto.DeliveryOrderDto;
import com.xdp.lib.models.PersistableEntity;
import com.xdp.utils.enums.DeliveryMethod;
import com.xdp.utils.enums.DeliveryOrderStatus;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.FieldDefaults;
import lombok.experimental.SuperBuilder;
import org.hibernate.annotations.GenericGenerator;

import java.time.LocalDate;

@Entity
@Getter@Setter
@SuperBuilder
@AllArgsConstructor
@NoArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
/**
 * Phiếu giao nhận
 * */
public class DeliveryOrder extends PersistableEntity<Long> {
    @Id
    @GenericGenerator(name = "id", strategy = "com.xdp.lib.generator.SnowflakeId")
    @GeneratedValue(generator = "id")
    Long id;
    String code;
    //Mã đơn hàng tham chiếu
    Long poId; //Tham chiếu tới danh sách PO đã tạo trong hệ thống
    Long poSupplierId; // Id nhà cung cấp theo đơn hàng
    String poSupplierName;//Tên nhà cung cấp theo đơn hàng
    LocalDate expectedDeliveryDate;//Ngày dự kiến giao hàng
    String deliveryPoint;//Địa điểm giao hàng
    DeliveryMethod deliveryMethod;//Hình thức vận chuyển: Nội bộ (Internal) /Nhà cung cấp (Supplier) /Bên thứ 3 (Third party)
    //Nếu là Nội bộ hoặc Nhà cung cấp --> null
    // Nếu là Bên thứ 3, chọn trong danh sách các đơn vị vận chuyển
    Long deliveryCompanyId; // Id Đơn vị vận chuyển
    String shipper; // nguời giao
    String recipient;// nguời  nhận
    String warehouse; // Kho lưu trữ
    @Enumerated(EnumType.STRING)
    DeliveryOrderStatus deliveryOrderStatus;

    public static DeliveryOrder of(Long cid, String uid, DeliveryOrderCommand cmd){
        return DeliveryOrder.builder()
                .companyId(cid)
                .createBy(uid)
                .updateBy(uid)
                .id(cmd.getId())
                .code(cmd.getCode())
                .poId(cmd.getPoId())
                .poSupplierId(cmd.getPoSupplierId())
                .poSupplierName(cmd.getPoSupplierName())
                .expectedDeliveryDate(cmd.getExpectedDeliveryDate())
                .deliveryPoint(cmd.getDeliveryPoint())
                .deliveryMethod(DeliveryMethod.fromCodeToValue(cmd.getDeliveryMethod()))
                .deliveryCompanyId(cmd.getDeliveryCompanyId())
                .shipper(cmd.getShipper())
                .recipient(cmd.getRecipient())
                .warehouse(cmd.getWarehouse())
                .deliveryOrderStatus(DeliveryOrderStatus.fromCodeToValue(cmd.getDeliveryOrderStatus()))
                .build();
    }

    public static DeliveryOrderDto toDto(DeliveryOrder deliveryOrder){
        return DeliveryOrderDto.builder()
                .createDate(deliveryOrder.getCreateDate())
                .modifiedDate(deliveryOrder.getModifiedDate())
                .createBy(deliveryOrder.getCreateBy())
                .updateBy(deliveryOrder.getUpdateBy())
                .id(deliveryOrder.getId())
                .code(deliveryOrder.getCode())
                .poId(deliveryOrder.getPoId())
                .poSupplierId(deliveryOrder.getPoSupplierId())
                .poSupplierName(deliveryOrder.getPoSupplierName())
                .expectedDeliveryDate(deliveryOrder.getExpectedDeliveryDate())
                .deliveryPoint(deliveryOrder.getDeliveryPoint())
                .deliveryMethod(DeliveryMethod.fromValueToCode(deliveryOrder.getDeliveryMethod()))
                .deliveryCompanyId(deliveryOrder.getDeliveryCompanyId())
                .shipper(deliveryOrder.getShipper())
                .recipient(deliveryOrder.getRecipient())
                .warehouse(deliveryOrder.getWarehouse())
                .deliveryOrderStatus(DeliveryOrderStatus.fromValueToCode(deliveryOrder.getDeliveryOrderStatus()))
                .build();
    }
}



