package com.xdp.utils.enums;

import lombok.Getter;

@Getter
public enum AdjustInvitationDocumentStateEnum {
    NEW("NEW"),
    PENDING("PENDING"),
    APPROVED("APPROVED"),
    REJECTED("REJECTED"),
    RECALL("RECALL"),
    CANCELED("CANCELED");

    private final String value;
    AdjustInvitationDocumentStateEnum(String value){
        this.value = value;
    }
}
