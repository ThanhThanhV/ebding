package com.xdp.utils.enums;

import lombok.Getter;

@Getter
public enum ProcurementRequestEnum {
    Normal(1),
    Bidding(2),;

    private final Integer value;
    ProcurementRequestEnum(Integer value){
        this.value = value;
    }
}
