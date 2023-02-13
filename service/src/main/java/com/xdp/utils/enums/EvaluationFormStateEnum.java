package com.xdp.utils.enums;

import lombok.Getter;

@Getter
public enum EvaluationFormStateEnum {
    NEW("NEW"),
    PENDING("PENDING"),
    CONFIRMED("CONFIRMED"),
    UNCONFIRMED("UNCONFIRMED"),
    CANCELED("CANCELED");

    private final String value;

    EvaluationFormStateEnum(String value){
        this.value = value;
    }
}
