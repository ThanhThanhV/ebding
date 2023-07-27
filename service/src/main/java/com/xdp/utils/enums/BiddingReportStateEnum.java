package com.xdp.utils.enums;

import lombok.Getter;

@Getter
public enum BiddingReportStateEnum {
    NEW("NEW"),
    PENDING("PENDING"),
    APPROVED("APPROVED"),
    REJECTED("REJECTED"),
    RECALL("RECALL"),
    CANCELED("CANCELED"),
    CANCELED_USER("CANCELED_USER");

    private final String value;
    BiddingReportStateEnum(String value){
        this.value = value;
    }
}
