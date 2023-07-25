package com.xdp.utils.enums;

import lombok.Getter;

@Getter
public enum SingleContractStateEnum {
    NEW("NEW"),
    CONFIRM("CONFIRM"),
    PENDING("PENDING"),
    APPROVED("APPROVED"),
    REJECT("REJECT"),
    RETRIEVE("RETRIEVE"),
    REJECT_VENDOR("CANCELED_VENDOR"),
    PENDING_VENDOR("PENDING_VENDOR"),
    APPROVED_VENDOR("APPROVED_VENDOR"),
    CANCELED_EOFFICE("CANCELED_EOFFICE");
    private final String value;

    SingleContractStateEnum(String value){
        this.value = value;
    }
}
