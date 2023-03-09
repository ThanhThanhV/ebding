package com.xdp.utils.enums;

import lombok.Getter;

@Getter
public enum DocumentStatusEnum {
    DRAFT("Draft"),
    SIGNING("InProgress"),
    SIGNED("Completed"),
    REJECTED("Rejected"),
    CANCELED("Canceled"),
    REFERENCE("Reference");

    private final String value;
    DocumentStatusEnum(String value){
        this.value = value;
    }
}
