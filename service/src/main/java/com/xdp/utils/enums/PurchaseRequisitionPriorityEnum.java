package com.xdp.utils.enums;

import lombok.Getter;

@Getter
public enum PurchaseRequisitionPriorityEnum {
    URGENT("1"),
    EMERGENCY("2"),
    NORMAL("3");

    private final String value;

    PurchaseRequisitionPriorityEnum(String value){
        this.value = value;
    }
}
