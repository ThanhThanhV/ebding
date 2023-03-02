package com.xdp.utils.enums;

import lombok.Getter;

@Getter
public enum DocumentStatusEnum {
    NORMAL("Draft"),
    SIGNING("In_Progress"),
    SIGNED("Completed"),
    REJECTED("Rejected"),
    CANCELED("Canceled"),
    REFERENCE("REFERENCE");

    private final String value;
    DocumentStatusEnum(String value){
        this.value = value;
    }
}
