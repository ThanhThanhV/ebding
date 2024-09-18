package com.xdp.utils.enums;

import lombok.Getter;

@Getter
public enum ProcurementRequestStateEnum {
    NEW("NEW"),
    PENDING("PENDING"),
    APPROVED("APPROVED"),
    REJECT("REJECT");

    private final String value;

    ProcurementRequestStateEnum(String value){
        this.value = value;
    }
}
