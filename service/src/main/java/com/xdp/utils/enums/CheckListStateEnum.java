package com.xdp.utils.enums;

import lombok.Getter;

@Getter
public enum CheckListStateEnum {
    NEW("New"),
    PENDING("Pending"),
    IN_PROGRESS("In_Progress"),
    COMPLETED("Completed"),
    REJECTED("Rejected"),
    CANCEL("Canceled");

    private final String value;
    CheckListStateEnum(String value){
        this.value = value;
    }
}
