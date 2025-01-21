package com.xdp.utils.enums;

import lombok.Getter;

@Getter
public enum StateEnum {
    NEW("NEW"),
    PENDING("PENDING"),
    APPROVED("APPROVED"),
    REJECTED("REJECTED"),
    CANCELED_EPROCURE("CANCELED_EPROCURE"),
    CANCELED_EOFFICE("CANCELED_EOFFICE"),
    RETRIEVE("RETRIEVE"),
    DELETE("DELETE"),
    ACTIVE("ACTIVE");

    private final String value;
    StateEnum(String value){
        this.value = value;
    }
}
