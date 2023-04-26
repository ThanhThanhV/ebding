package com.xdp.utils.enums;

import lombok.Getter;

@Getter
public enum BpApprovalStateEnum {
    NEW("NEW"),
    PENDING("PENDING"),
    APPROVED("APPROVED"),
    REJECTED("REJECTED"),
    RECALL("RECALL"),
    CANCELED("CANCELED"),
    SENT("SENT");
    private final String value;

    BpApprovalStateEnum(String value) {
        this.value = value;
    }
}
