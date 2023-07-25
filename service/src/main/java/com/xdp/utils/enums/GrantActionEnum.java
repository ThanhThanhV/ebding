package com.xdp.utils.enums;

import lombok.Getter;

@Getter
public enum GrantActionEnum {
    CREATE_GROUP("CREATE_GROUP"),
    GRANT_USER("GRANT_USER");

    private final String value;
    GrantActionEnum(String value){
        this.value = value;
    }
}
