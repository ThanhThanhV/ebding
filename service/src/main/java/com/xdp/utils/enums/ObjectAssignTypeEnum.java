package com.xdp.utils.enums;

import lombok.Getter;

@Getter
public enum ObjectAssignTypeEnum {
    ASSIGN("Assign"),
    SWITCH("Switch"),
    TASK("Task"),
    ;

    private final String value;
    ObjectAssignTypeEnum(String value){
        this.value = value;
    }

    public static ObjectAssignTypeEnum of(String val) {
        for(ObjectAssignTypeEnum s : values()){
            if (s.getValue().equals(val)) return s;
        }
        return null;
    }

    public static ObjectAssignTypeEnum getDefault() {
        return TASK;
    }
}
