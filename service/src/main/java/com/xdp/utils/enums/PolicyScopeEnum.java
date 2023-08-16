package com.xdp.utils.enums;

import lombok.Getter;

@Getter
public enum PolicyScopeEnum {
    CREATE_BY_ME("CREATE_BY_ME"),
    ASSIGNEE_ME("ASSIGNEE_ME"),
    VIEW_ALL("VIEW_ALL"),
    FOLLOW_ORGANIZATION("FOLLOW_ORGANIZATION"),
    FOLLOW_PACKAGE("FOLLOW_PACKAGE");

    private final String value;
    PolicyScopeEnum(String value){
        this.value = value;
    }
}
