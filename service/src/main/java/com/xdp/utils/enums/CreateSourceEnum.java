package com.xdp.utils.enums;

import lombok.Getter;

@Getter
public enum CreateSourceEnum {
    VENDOR_SHORT_LIST("VENDOR_SHORT_LIST"),
    VENDOR_MANUAL("VENDOR_MANUAL"),
    VENDOR_REGISTRY("VENDOR_REGISTRY");

    private final String value;
    CreateSourceEnum(String value){
        this.value = value;
    }
}
