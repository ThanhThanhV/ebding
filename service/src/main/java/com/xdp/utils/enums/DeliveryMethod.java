package com.xdp.utils.enums;

import com.xdp.utils.constant.BiddingActivities;
import lombok.Getter;

import java.util.Objects;

/**
 * Hình thức vận chuyển
 * */
@Getter
public enum DeliveryMethod {
    INTERNAL((short)1),// Nội bộ  TVTK((short) 1),
    SUPPLIER((short)2),// Nhà cung cấp    TVTK((short) 1),
    THIRD_PARTY((short)3);//Bên thứ 3


    private final Short code;

    DeliveryMethod(Short code) {
        this.code = code;
    }


    public static DeliveryMethod fromCodeToValue(Short code) {
        for (DeliveryMethod method : DeliveryMethod.values()) {
            if (Objects.equals(method.getCode(), code)) {
                return method;
            }
        }
        throw new IllegalArgumentException("Unexpected code: " + code);
    }

    public static Short fromValueToCode(DeliveryMethod value) {
        for (DeliveryMethod method : DeliveryMethod.values()) {
            if (method == value) {
                return method.getCode();
            }
        }
        throw new IllegalArgumentException("Unexpected value: " + value);
    }
}
