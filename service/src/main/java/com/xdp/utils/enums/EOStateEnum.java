package com.xdp.utils.enums;

import lombok.Getter;

@Getter
public enum EOStateEnum {
    DRAFT("Draft"),
    SIGNING("InProgress"),
    APPROVED("Completed"),
    REJECTED("Rejected"),
    CANCELED("Canceled"),
    RETURNED("Returned");

    private final String value;
    EOStateEnum(String value){
        this.value = value;
    }
}
