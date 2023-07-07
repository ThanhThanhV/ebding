package com.xdp.utils.enums;

import lombok.Getter;

@Getter
public enum CurrencyCodeEnum {
    VND("VND"),
    USD("USD");

    private final String value;
    CurrencyCodeEnum(String value){
        this.value = value;
    }
}
