package com.xdp.utils.enums;

import lombok.Getter;

@Getter
public enum VspStateEnum {
    NEW("NEW"),
    PENDING("PENDING"),
    CONFIRMED("CONFIRMED"),
    APPROVED("APPROVED"),
    REJECTED("REJECTED"),
    CANCEL("CANCEL"),
    CANCELED("CANCELED"),
    RECALL("RECALL"),
    INIT("INIT");

    private final String value;

    VspStateEnum(String value){
        this.value = value;
    }
}
