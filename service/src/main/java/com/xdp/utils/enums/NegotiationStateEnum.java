package com.xdp.utils.enums;

import lombok.Getter;

@Getter
public enum NegotiationStateEnum {
    NEW("NEW"),
    ADJUST("ADJUST"),
    CONFIRM("CONFIRM"),
    PENDING("PENDING"),
    APPROVED("APPROVED"),
    REJECT("REJECT"),
    CANCELED("CANCELED"),
    CANCELED_EOFFICE("CANCELED_EOFFICE"),
    CANCELED_USER("CANCELED_USER"),
    REJECT_VENDOR("CANCELED_VENDOR"),
    PENDING_VENDOR("PENDING_VENDOR"),
    APPROVED_VENDOR("APPROVED_VENDOR"),
    RETRIEVE_VENDOR("RETRIEVE_VENDOR"),
    RETRIEVE("RETRIEVE");

    private final String value;

    NegotiationStateEnum(String value){
        this.value = value;
    }
}
