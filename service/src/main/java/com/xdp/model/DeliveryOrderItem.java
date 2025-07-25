package com.xdp.model;

import com.xdp.command.DeliveryOrderItemCommand;
import com.xdp.dto.DeliveryOrderItemDto;
import com.xdp.lib.models.PersistableEntity;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.FieldDefaults;
import lombok.experimental.SuperBuilder;
import org.hibernate.annotations.GenericGenerator;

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
    String unitCode;// Đơn vị tính
    String origin; // xuất xứ
    @Column(length = 3000)
    String note;// Ghi chú
    String prCode;

    public static DeliveryOrderItem of(Long cid, String uid, DeliveryOrderItemCommand command) {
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
                .prCode(command.getPrCode())
                .unitCode(command.getUnitCode())
                .note(command.getNote())
                .origin(command.getOrigin())
                .build();
    }

    public static DeliveryOrderItemDto toDto(DeliveryOrderItem entity) {
        return DeliveryOrderItemDto.builder()
                .id(entity.getId())
                .deliveryOrderId(entity.getDeliveryOrderId())
                .itemCode(entity.getItemCode())
                .itemName(entity.getItemName())
                .requestQty(entity.getRequestQty())
                .actualQty(entity.getActualQty())
                .unitCode(entity.getUnitCode())
                .note(entity.getNote())
                .prCode(entity.prCode)
                .origin(entity.getOrigin())
                .build();
    }
}
