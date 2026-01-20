package com.xdp.utils.enums;

import lombok.Getter;

@Getter
public enum ProcurementRequestStateEnum {
    NEW("NEW"),
    CANCELLED("CANCELLED"),
    CANCELED("CANCELED"),
    PENDING("PENDING"),
    APPROVED("APPROVED"),
    REJECT("REJECT"),
    RETURNED("RETURNED"),
    COMPLETED("COMPLETED");

    private final String value;

    ProcurementRequestStateEnum(String value){
        this.value = value;
    }
}
