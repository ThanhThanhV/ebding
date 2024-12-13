package com.xdp.utils.enums;

import lombok.Getter;

@Getter
public enum ProcurementRequestEnum {
    Normal(1),
    Bidding(2),
    Special(3);

    private final Integer value;
    ProcurementRequestEnum(Integer value){
        this.value = value;
    }
}
