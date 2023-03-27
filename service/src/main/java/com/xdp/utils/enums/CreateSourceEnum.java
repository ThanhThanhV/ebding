package com.xdp.utils.enums;

import lombok.Getter;

@Getter
public enum CreateSourceEnum {
    VENDOR_SHORT_LIST("SHORT_LIST"),
    VENDOR_MANUAL("MANUAL"),
    VENDOR_REGISTRY("REGISTRY");

    private final String value;
    CreateSourceEnum(String value){
        this.value = value;
    }
}
