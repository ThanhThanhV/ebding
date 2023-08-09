package com.xdp.utils.enums;

import lombok.Getter;

@Getter
public enum EvaluationDocumentStateEnum {
    NEW("NEW"),
    PENDING("PENDING"),
    APPROVED("APPROVED"),
    REJECTED("REJECTED"),
    RETRIEVE("RETRIEVE"),
    RECALL("RECALL"),
    CANCELED("CANCELED");

    private final String value;
    EvaluationDocumentStateEnum(String value){
        this.value = value;
    }
}
