package com.xdp.utils.enums;

import lombok.Getter;

@Getter
public enum HsMethodEnum {
//    phương pháp xử lý tình huống
    INVITE_NEGOTIATE("INVITE_NEGOTIATE"),
    RE_OFFER("RE_OFFER"),
    ADJUST_BUDGET("ADJUST_BUDGET"),
    OTHER("OTHER");

    private final String value;

    HsMethodEnum(String value){
        this.value = value;
    }
}
