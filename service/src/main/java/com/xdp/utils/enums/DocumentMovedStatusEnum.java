package com.xdp.utils.enums;

import lombok.Getter;

@Getter
public enum DocumentMovedStatusEnum {
    YET("Yet"),
    SUCCESS("Success"),
    RETRYING("Retrying"),
    IN_PROGRESS("In_Progress"),
    FAILED("Failed");
    private final String value;
    DocumentMovedStatusEnum(String value){
        this.value = value;
    }
}
