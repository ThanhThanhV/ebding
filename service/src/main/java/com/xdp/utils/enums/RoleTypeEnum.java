package com.xdp.utils.enums;

import lombok.Getter;

@Getter
public enum RoleTypeEnum {
    OWNER("OWNER"),
    MEMBER("MEMBER"),
    FOLLOW("FOLLOW"),
    LEADER("LEADER");

    private final String value;
    RoleTypeEnum(String value){
        this.value = value;
    }
}
