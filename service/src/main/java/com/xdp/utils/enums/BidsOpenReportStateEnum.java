package com.xdp.utils.enums;

import lombok.Getter;

@Getter
public enum BidsOpenReportStateEnum {
    NEW("NEW"),
    PENDING("PENDING"),
    APPROVED("APPROVED"),
    REJECTED("REJECTED"),
    CANCELED("CANCELED"),
    RECALL("RECALL");

    private final String value;

    BidsOpenReportStateEnum(String value) {
        this.value = value;
    }
}
