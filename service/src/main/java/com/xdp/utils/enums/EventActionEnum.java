package com.xdp.utils.enums;

import lombok.Getter;

@Getter
public enum EventActionEnum {
    CREATE("CREATE"),
    CREATE_USER("CREATE_USER"),
    LIKE_PACKAGE("LIKE_PACKAGE"),
    ADD_PACKAGE("ADD_PACKAGE"),
    UPDATE("UPDATE"),
    LIKE("LIKE"),
    APPROVE("APPROVE"),
    REJECT("REJECT");

    private final String value;
    EventActionEnum(String value){
        this.value = value;
    }
}
