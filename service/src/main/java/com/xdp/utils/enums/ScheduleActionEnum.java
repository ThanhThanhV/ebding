package com.xdp.utils.enums;

import lombok.Getter;

@Getter
public enum ScheduleActionEnum {
    REMIND_CHECK_LIST("REMIND_CHECK_LIST"),
    DEADLINE_RE_OFFER("DEADLINE_RE_OFFER"),
    CLOSE_PACKAGE("CLOSE_PACKAGE"),
    ;

    private final String value;
    ScheduleActionEnum(String value){
        this.value = value;
    }
}
