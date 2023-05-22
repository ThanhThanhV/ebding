package com.xdp.utils.enums;

import lombok.Getter;

@Getter
public enum ActivityStateEnum {
    IN_PROGRESS("IN_PROGRESS"),
    CANCELED("CANCELED"),
    COMPLETED("COMPLETED"),
    REOPEN("REOPEN"),
    REVIEWING("REVIEWING"),
    DEFERRED("DEFERRED");

    private final String value;
    ActivityStateEnum(String value){
        this.value = value;
    }
}
