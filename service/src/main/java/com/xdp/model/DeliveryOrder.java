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
    String referenceObjectType; // đổi tượng tham chếu
    String referenceObjectId; // bản ghi tham chiếu
    Long poSupplierId; // Id nhà cung cấp theo đơn hàng
    String poSupplierName;//Tên nhà cung cấp theo đơn hàng
    LocalDate expectedDeliveryDate;//Ngày dự kiến giao hàng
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
                .referenceObjectType(cmd.getReferenceObjectType())
                .referenceObjectId(cmd.getReferenceObjectId())
                .poSupplierId(cmd.getPoSupplierId())
                .poSupplierName(cmd.getPoSupplierName())
                .expectedDeliveryDate(cmd.getExpectedDeliveryDate())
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
                .poSupplierId(deliveryOrder.getPoSupplierId())
                .poSupplierName(deliveryOrder.getPoSupplierName())
                .expectedDeliveryDate(deliveryOrder.getExpectedDeliveryDate())
                .referenceObjectType(deliveryOrder.getReferenceObjectType())
                .referenceObjectId(deliveryOrder.getReferenceObjectId())
                .warehouse(deliveryOrder.getWarehouse())
                .deliveryOrderStatus(DeliveryOrderStatus.fromValueToCode(deliveryOrder.getDeliveryOrderStatus()))
                .build();
    }
}



