package com.xdp.utils.enums;

import com.xdp.bsrlib.utils.enums.DocumentTypeEnum;
import lombok.Getter;

import java.util.Objects;

@Getter
public enum EOStateEnum {
    DRAFT("Draft"),
    SIGNING("InProgress"),
    APPROVED("Completed"),
    REJECTED("Rejected"),
    CANCELED("Canceled"),
    RETURNED("Returned");

    private final String value;
    EOStateEnum(String value){
        this.value = value;
    }

    public static EOStateEnum of(String value) {
        for(EOStateEnum s : values()){
            if (Objects.equals(s.getValue(), value)) {
                return s;
            }
        }
        return null;
    }
}
