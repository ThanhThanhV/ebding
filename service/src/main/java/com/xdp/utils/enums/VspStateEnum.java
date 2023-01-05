package com.xdp.utils.enums;

import lombok.Getter;

@Getter
public enum VspStateEnum {
    NEW("NEW"),
    PENDING("PENDING"),
    APPROVED("APPROVED"),
    REJECTED("REJECTED");

    private final String value;

    VspStateEnum(String value){
        this.value = value;
    }
}
