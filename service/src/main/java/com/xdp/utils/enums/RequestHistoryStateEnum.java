package com.xdp.utils.enums;

import lombok.Getter;

import java.util.Objects;

@Getter
public enum RequestHistoryStateEnum {
    DRAFT("Draft"),
    IN_PROGRESS("InProgress"),
    COMPLETED("Completed"),
    RETURNED("Returned"),
    REJECTED("Rejected"),
    ERROR("Error");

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
