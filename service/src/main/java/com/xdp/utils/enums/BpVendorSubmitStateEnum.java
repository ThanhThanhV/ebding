package com.xdp.utils.enums;

import lombok.Getter;

import java.util.Objects;

@Getter
public enum BpVendorSubmitStateEnum {
    ONLINE("ONLINE"), // trực tuyến
    EXPRESS_DELIVERY("EXPRESS_DELIVERY"); // chuyển phát nhanh

    private final String value;
    BpVendorSubmitStateEnum(String value){
        this.value = value;
    }

    public static BpVendorSubmitStateEnum of(String value) {
        for(BpVendorSubmitStateEnum s : values()){
            if (Objects.equals(s.getValue(), value)) {
                return s;
            }
        }
        return null;
    }
}
