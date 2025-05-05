package com.xdp.utils.enums;

import lombok.Getter;

import java.util.Objects;

@Getter
public enum DeliveryOrderStatus {
    NEW((short)1),//Tạo mới
    PENDING((short)2),//Chờ phê duyệt
    APPROVED((short)3),//Đã phê duyệt
    DELIVERING((short)4),// Đang giao hàng
    RECEIVED((short)5),//Đã đến kho
    SAVE((short)6);//Lưu kho


    private final Short code;

    DeliveryOrderStatus(Short code) {
        this.code = code;
    }


    public static DeliveryOrderStatus fromCodeToValue(Short code) {
        for (DeliveryOrderStatus status : DeliveryOrderStatus.values()) {
            if (Objects.equals(status.getCode(), code)) {
                return status;
            }
        }
        throw new IllegalArgumentException("Unexpected code: " + code);
    }

    public static Short fromValueToCode(DeliveryOrderStatus value) {
        for (DeliveryOrderStatus status : DeliveryOrderStatus.values()) {
            if (status == value) {
                return status.getCode();
            }
        }
        throw new IllegalArgumentException("Unexpected value: " + value);
    }
}
