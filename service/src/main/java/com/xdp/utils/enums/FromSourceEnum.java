package com.xdp.utils.enums;

import lombok.Getter;

@Getter
public enum FromSourceEnum {
    PORTAL("PORTAL"),
    ADMIN("ADMIN");

    private final String value;
    FromSourceEnum(String value){
        this.value = value;
    }
}
