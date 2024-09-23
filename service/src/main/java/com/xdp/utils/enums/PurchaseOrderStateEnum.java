package com.xdp.utils.enums;

import lombok.Getter;

@Getter
public enum PurchaseOrderStateEnum {
    NEW("NEW"),
    PENDING("PENDING"),
    APPROVED("APPROVED"),
    REJECT("REJECT");

    private final String value;

    PurchaseOrderStateEnum(String value){
        this.value = value;
    }

}
