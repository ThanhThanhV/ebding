package com.xdp.utils.enums;

import lombok.Getter;

@Getter
public enum EOStateEnum {
    SIGNING("SIGNING"),
    APPROVED("APPROVED"),
    REJECTED("REJECTED"),
    CANCELED("CANCELED");

    private final String value;
    EOStateEnum(String value){
        this.value = value;
    }
}
