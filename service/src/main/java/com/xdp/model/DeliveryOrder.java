package com.xdp.model;

import com.xdp.command.DeliveryOrderCommand;
import com.xdp.dto.DeliveryOrderDto;
import com.xdp.lib.annotation.IdSnowflake;
import com.xdp.lib.models.PersistableEntity;
import com.xdp.utils.enums.DeliveryMethod;
import com.xdp.utils.enums.DeliveryOrderStatus;
import com.xdp.workflow.sdk.model.WorkflowProcess;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.FieldDefaults;
import lombok.experimental.SuperBuilder;
import org.hibernate.annotations.UuidGenerator;

import java.time.LocalDate;
import java.time.Instant;

@Entity
@Getter@Setter
@SuperBuilder
@AllArgsConstructor
@NoArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
/**
 * Phiếu giao nhận
 * */
public class DeliveryOrder extends PersistableEntity<Long> implements WorkflowProcess {
    @Id
    @IdSnowflake
    @GeneratedValue(generator = "id")
    Long id;
    String code;
    String referenceObjectType; // đổi tượng tham chếu
    Long referenceObjectId; // bản ghi tham chiếu
    String vendorCode; // Id nhà cung cấp theo đơn hàng
    String vendorName;//Tên nhà cung cấp theo đơn hàng
    @Column(columnDefinition = "TIMESTAMP WITH TIME ZONE")
    Instant expectedDeliveryDate;//Ngày dự kiến giao hàng
    String warehouse; // Kho lưu trữ
    private String state;
    private Long processInstanceId;
    private String biddingPackageId;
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
                .vendorCode(cmd.getVendorCode())
                .vendorName(cmd.getVendorName())
                .expectedDeliveryDate(cmd.getExpectedDeliveryDate())
                .warehouse(cmd.getWarehouse())
                .state(cmd.getState())
                .processInstanceId(cmd.getProcessInstanceId())
                .biddingPackageId(cmd.getBiddingPackageId())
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
                .vendorCode(deliveryOrder.getVendorCode())
                .vendorName(deliveryOrder.getVendorName())
                .expectedDeliveryDate(deliveryOrder.getExpectedDeliveryDate())
                .referenceObjectType(deliveryOrder.getReferenceObjectType())
                .referenceObjectId(deliveryOrder.getReferenceObjectId())
                .warehouse(deliveryOrder.getWarehouse())
                .state(deliveryOrder.getState())
                .processInstanceId(deliveryOrder.getProcessInstanceId())
                .biddingPackageId(deliveryOrder.getBiddingPackageId())
                .deliveryOrderStatus(DeliveryOrderStatus.fromValueToCode(deliveryOrder.getDeliveryOrderStatus()))
                .build();
    }
}



