package com.xdp.utils.enums;

import lombok.Getter;

@Getter
public enum SmbActionEnum {
    UPDATE_GRANT_FOLDER("UPDATE_GRANT_FOLDER"),
    MOVE_FILE("MOVE_FILE"),
    DETAIL_FILE("DETAIL_FILE"),
    UPDATE_GRANT_FILE("UPDATE_GRANT_FILE");

    private final String value;
    SmbActionEnum(String value){
        this.value = value;
    }
}
