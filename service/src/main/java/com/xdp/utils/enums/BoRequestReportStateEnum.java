package com.xdp.utils.enums;

import lombok.Getter;

@Getter
public enum BoRequestReportStateEnum {
    NEW("NEW"),
    PENDING("PENDING"),
    APPROVED("APPROVED"),
    REJECTED("REJECTED"),
    CANCELED("CANCELED"),
    RECALL("RECALL"),
    SENT("SENT");

    private final String value;

    BoRequestReportStateEnum(String value){
        this.value = value;
    }
}
