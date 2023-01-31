package com.xdp.utils.enums;

import lombok.Getter;

@Getter
public enum EvaluationFormStateEnum {
    NEW("NEW"),
    PENDING("PENDING"),
    CONFIRMED("CONFIRMED"),
    UNCONFIRMED("UNCONFIRMED"),
    REJECTED("REJECTED");

    private final String value;

    EvaluationFormStateEnum(String value){
        this.value = value;
    }
}
