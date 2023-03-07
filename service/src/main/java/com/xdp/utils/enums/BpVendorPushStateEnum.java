package com.xdp.utils.enums;

import lombok.Getter;

import java.util.Objects;

@Getter
public enum BpVendorPushStateEnum {
    WAITING("WAITING"),
    PUBLISHED("PUBLISHED");

    private final String value;
    BpVendorPushStateEnum(String value){
        this.value = value;
    }

    public static BpVendorPushStateEnum of(String value) {
        for(BpVendorPushStateEnum s : values()){
            if (Objects.equals(s.getValue(), value)) {
                return s;
            }
        }
        return null;
    }
}
