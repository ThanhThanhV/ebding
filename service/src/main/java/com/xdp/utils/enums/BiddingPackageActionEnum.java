package com.xdp.utils.enums;

import lombok.Getter;

@Getter
public enum BiddingPackageActionEnum {
    CLOSE_PACKAGE("CLOSE_PACKAGE");

    private final String value;
    BiddingPackageActionEnum(String value){
        this.value = value;
    }
}
