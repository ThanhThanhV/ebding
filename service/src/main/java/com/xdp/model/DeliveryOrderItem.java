package com.xdp.model;

import com.xdp.command.DeliveryOrderItemCommand;
import com.xdp.dto.DeliveryOrderItemDto;
import com.xdp.lib.models.PersistableEntity;
import com.xdp.utils.enums.ItemStatus;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.FieldDefaults;
import lombok.experimental.SuperBuilder;
import org.hibernate.annotations.GenericGenerator;

import java.math.BigDecimal;

@Entity
@Getter
@Setter
@SuperBuilder
@AllArgsConstructor
@NoArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
/**
 * Thông tin sản phẩm trong phiếu giao nhận
 * */
public class DeliveryOrderItem extends PersistableEntity<Long> {
    @Id
    @GenericGenerator(name = "id", strategy = "com.xdp.lib.generator.SnowflakeId")
    @GeneratedValue(generator = "id")
    Long id;
    Long deliveryOrderId; // Id Phiếu giao nhận
    String itemCode;// Code sản phẩm
    String itemName;//Tên hàng hóa dịch vụ
    Integer requestQty;// Số lượng yêu cầu
    Integer actualQty;// Số lượng thực nhận
    String unitId;// Đơn vị tính
    BigDecimal unitPrice;
    BigDecimal tax;
    @Enumerated(EnumType.STRING)
    ItemStatus itemStatus;// Tình trạng hàng hóa khi nhận
    Integer returnQuantity;// Số lượng trả
    String note;// Ghi chú
    public static DeliveryOrderItem of(Long cid, String uid, DeliveryOrderItemCommand command){
        return DeliveryOrderItem.builder()
                .companyId(cid)
                .createBy(uid)
                .updateBy(uid)
                .id(command.getId())
                .deliveryOrderId(command.getDeliveryOrderId())
                .itemCode(command.getItemCode())
                .itemName(command.getItemName())
                .requestQty(command.getRequestQty())
                .actualQty(command.getActualQty())
                .unitId(command.getUnitId())
                .itemStatus(ItemStatus.fromCodeToValue(command.getItemStatus()))
                .returnQuantity(command.getReturnQuantity())
                .note(command.getNote())
                .unitPrice(command.getUnitPrice())
                .tax(command.getTax())
                .build();
    }
    public static DeliveryOrderItemDto toDto(DeliveryOrderItem entity){
        return DeliveryOrderItemDto.builder()
                .id(entity.getId())
                .deliveryOrderId(entity.getDeliveryOrderId())
                .itemCode(entity.getItemCode())
                .itemName(entity.getItemName())
                .requestQty(entity.getRequestQty())
                .actualQty(entity.getActualQty())
                .unitId(entity.getUnitId())
                .itemStatus(ItemStatus.fromValueToCode(entity.getItemStatus()))
                .returnQuantity(entity.getReturnQuantity())
                .note(entity.getNote())
                .unitPrice(entity.getUnitPrice())
                .tax(entity.getTax())
                .build();
    }
}
