package com.xdp.utils.enums;

import lombok.Getter;

@Getter
public enum ActionTypeEnum {
    DOWNLOAD("DOWNLOAD"),
    VIEW("VIEW");

    private final String value;
    ActionTypeEnum(String value){
        this.value = value;
    }
}
