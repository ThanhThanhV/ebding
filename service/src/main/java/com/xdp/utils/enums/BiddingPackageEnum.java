package com.xdp.utils.enums;

import lombok.Getter;

@Getter
public enum BiddingPackageEnum {
    PENDING("PENDING"),
    APPROVED("APPROVED"),
    REJECTED("REJECTED"),
    DELETED("DELETED");

    private final String value;
    BiddingPackageEnum(String value){
        this.value = value;
    }
}
