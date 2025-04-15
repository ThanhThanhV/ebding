package com.xdp.utils.enums;

import lombok.Getter;

import java.util.Objects;

@Getter
public enum ItemStatus {
    GOOD((short)0),// tỐt
    POOR((short)1);//Kém

    private final Short code;

    ItemStatus(Short code) {
        this.code = code;
    }


    public static ItemStatus fromCodeToValue(Short code) {
        for (ItemStatus status : ItemStatus.values()) {
            if (Objects.equals(status.getCode(), code)) {
                return status;
            }
        }
        throw new IllegalArgumentException("Unexpected code: " + code);
    }

    public static Short fromValueToCode(ItemStatus value) {
        for (ItemStatus status : ItemStatus.values()) {
            if (status == value) {
                return status.getCode();
            }
        }
        throw new IllegalArgumentException("Unexpected value: " + value);
    }
}
