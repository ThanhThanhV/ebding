package com.xdp.utils.enums;

import lombok.Getter;

@Getter
public enum HsStateEnum {
    NEW("NEW"),
    PENDING("PENDING"),
    APPROVED("APPROVED"),
    REJECTED("REJECTED"),
    RECALL("RECALL"),
    CANCELED("CANCELED"),
    SENT("SENT");
    private final String value;

    HsStateEnum(String value) {
        this.value = value;
    }
}
