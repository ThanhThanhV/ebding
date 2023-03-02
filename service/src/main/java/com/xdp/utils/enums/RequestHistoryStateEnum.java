package com.xdp.utils.enums;

import lombok.Getter;

import java.util.Objects;

@Getter
public enum RequestHistoryStateEnum {
    DRAFT("Draft"),
    IN_PROGRESS("In_Progress"),
    COMPLETED("Completed");

    private final String value;
    RequestHistoryStateEnum(String value){
        this.value = value;
    }

    public static RequestHistoryStateEnum of(String value) {
        for(RequestHistoryStateEnum s : values()){
            if (Objects.equals(s.getValue(), value)) {
                return s;
            }
        }
        return null;
    }
}
