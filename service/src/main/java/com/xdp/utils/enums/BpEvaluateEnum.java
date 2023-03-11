package com.xdp.utils.enums;

import lombok.Getter;

@Getter
public enum BpEvaluateEnum {
    ALLOW_OPEN("ALLOW_OPEN"),
    ALLOW_EXTEND("ALLOW_EXTEND"),
    ALLOW_REQUEST_OPEN("ALLOW_REQUEST_OPEN");

    private final String value;
    BpEvaluateEnum(String value){
        this.value = value;
    }
}
