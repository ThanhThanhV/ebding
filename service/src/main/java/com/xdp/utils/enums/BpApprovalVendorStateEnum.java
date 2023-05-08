package com.xdp.utils.enums;

import lombok.Getter;

@Getter
public enum BpApprovalVendorStateEnum {
    UNSENT ("UNSENT"),
    SENT("SENT");

    private final String value;

    BpApprovalVendorStateEnum(String value){
        this.value = value;
    }
}
