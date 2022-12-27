package com.xdp.utils.enums;

import lombok.Getter;

@Getter
public enum BiddingPackageEnum {
    WAITING_FOR_APPROVAL("WAITING_FOR_APPROVAL"),
    APPROVED("APPROVED"),
    REJECTED("REJECTED"),
    DELETED("DELETED");

    private final String value;
    BiddingPackageEnum(String value){
        this.value = value;
    }
}
