package com.xdp.utils.enums;

import lombok.Getter;

import java.util.Objects;

@Getter
public enum CommonStateEnum {
    YES("yes"),
    NO("no");

    private final String value;
    CommonStateEnum(String value){
        this.value = value;
    }

    public static CommonStateEnum of(String value) {
        for(CommonStateEnum s : values()){
            if (Objects.equals(s.getValue(), value)) {
                return s;
            }
        }
        return null;
    }
}
