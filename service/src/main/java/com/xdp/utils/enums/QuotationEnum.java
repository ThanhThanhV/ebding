package com.xdp.utils.enums;

import lombok.Getter;

@Getter
public enum  QuotationEnum {
    ACTIVE("ACTIVE"),
    DRAFT("DRAFT"),
    INACTIVE("INACTIVE"),
    CANCEL("CANCEL");

    private final String value;

    QuotationEnum(String value) {
        this.value = value;
    }
}
