package com.xdp.utils.enums;

import lombok.Getter;

@Getter
public enum SignMethodEnum {
    SELF_APPROVE("SELF_APPROVE"),
    REMOTE("REMOTE");

    private final String value;
    SignMethodEnum(String value){
        this.value = value;
    }
}
