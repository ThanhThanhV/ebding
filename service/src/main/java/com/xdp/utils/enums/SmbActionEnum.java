package com.xdp.utils.enums;

import lombok.Getter;

@Getter
public enum SmbActionEnum {
    UPDATE_GRAND_FOLDER("UPDATE_GRAND_FOLDER"),
    MOVE_FILE("MOVE_FILE"),
    DETAIL_FILE("DETAIL_FILE"),
    UPDATE_GRAND_FILE("UPDATE_GRAND_FILE");

    private final String value;
    SmbActionEnum(String value){
        this.value = value;
    }
}
