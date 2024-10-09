package com.xdp.utils.enums;

import lombok.Getter;

@Getter
public enum ProcurementPlanStateEnum {
    NEW("NEW"),
    PENDING("PENDING"),
    APPROVED("APPROVED"),
    REJECT("REJECT");

    private final String value;

    ProcurementPlanStateEnum(String value){
        this.value = value;
    }

}
