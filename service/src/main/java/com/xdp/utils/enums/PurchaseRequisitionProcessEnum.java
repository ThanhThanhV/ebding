package com.xdp.utils.enums;

import lombok.Getter;

@Getter
public enum PurchaseRequisitionProcessEnum {
    NEW("NEW"),
    PROCESSING("PROCESSING"),
    COMPLETE("COMPLETE");

    private final String value;
    PurchaseRequisitionProcessEnum(String value){
        this.value = value;
    }
}
