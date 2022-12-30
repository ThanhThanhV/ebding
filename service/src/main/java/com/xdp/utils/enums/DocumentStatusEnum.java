package com.xdp.utils.enums;

import lombok.Getter;

@Getter
public enum DocumentStatusEnum {
    NORMAL("NORMAL"),
    SIGNING("SIGNING"),
    SIGNED("SIGNED"),
    REJECTED("REJECTED"),
    CANCELED("CANCELED"),
    REFERENCE("REFERENCE");

    private final String value;
    DocumentStatusEnum(String value){
        this.value = value;
    }
}
