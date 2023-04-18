package com.xdp.utils.enums;

import lombok.Getter;

@Getter
public enum BiddingPackageItemEnum {
    NORMAL("NORMAL"),
    CANCELED("CANCELED");

    private final String value;
    BiddingPackageItemEnum(String value){
        this.value = value;
    }
}
