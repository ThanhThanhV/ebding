package com.xdp.utils.enums;

import com.xdp.ebiddinglib.utils.enums.DocumentTypeEnum;
import lombok.Getter;

@Getter
public enum ObjectAssignStateEnum {
    NEW("New"),
    PENDING("Pending"),
    IN_PROGRESS("In_Progress"),
    COMPLETED("Completed"),
    REJECTED("Rejected"),
    CANCEL("Canceled"),
    OLDER("Older"),
    CURRENT("Current"),
    ;

    private final String value;
    ObjectAssignStateEnum(String value){
        this.value = value;
    }

    public static ObjectAssignStateEnum of(String val) {
        for(ObjectAssignStateEnum s : values()){
            if (s.getValue().equals(val)) return s;
        }
        return null;
    }
}
