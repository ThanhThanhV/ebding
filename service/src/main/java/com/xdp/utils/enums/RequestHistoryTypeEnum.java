package com.xdp.utils.enums;

import lombok.Getter;

import java.util.Objects;

@Getter
public enum RequestHistoryTypeEnum {
    DRAFT("DRAFT"),
    MOVE_FILE("MOVE_FILE"),
    GRAND_ACL("GRAND_ACL"),
    AGREEMENT_EOFFICE("AGREEMENT_EOFFICE"),
    SIGN_EOFFICE("SIGN_EOFFICE");

    private final String value;
    RequestHistoryTypeEnum(String value){
        this.value = value;
    }

    public static RequestHistoryTypeEnum of(String value) {
        for(RequestHistoryTypeEnum s : values()){
            if (Objects.equals(s.getValue(), value)) {
                return s;
            }
        }
        return null;
    }
}
