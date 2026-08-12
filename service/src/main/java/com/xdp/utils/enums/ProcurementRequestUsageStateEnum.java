package com.xdp.utils.enums;

import lombok.Getter;

@Getter
public enum ProcurementRequestUsageStateEnum {
    OPEN("OPEN"),
    CLOSED("CLOSED");

    private final String value;

    ProcurementRequestUsageStateEnum(String value) {
        this.value = value;
    }
}
