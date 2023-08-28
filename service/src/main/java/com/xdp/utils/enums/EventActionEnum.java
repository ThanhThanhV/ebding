package com.xdp.utils.enums;

import lombok.Getter;

@Getter
public enum EventActionEnum {
    CREATE("CREATE"),
    CREATE_USER("CREATE_USER"),
    LIKE_PACKAGE("LIKE_PACKAGE"),
    RAISE_VENDOR_LIKE("RAISE_VENDOR_LIKE"),
    ADD_PACKAGE("ADD_PACKAGE"),
    UPDATE("UPDATE"),
    LIKE("LIKE"),
    APPROVE("APPROVE"),
    REJECT("REJECT"),
    MOVE_FILE_TO_SERVER("MOVE_FILE_TO_SERVER"),
    BIDDING_PACKAGE_CHANGE_STATE("BIDDING_PACKAGE_CHANGE_STATE"),
    SUBMIT_CONFIRM_FILE("SUBMIT_CONFIRM_FILE"),
    SEND_REGISTER_FILE("SEND_REGISTER_FILE"),
    SEND_QUESTION("SEND_QUESTION"),
    SEND_ANSWER("SEND_ANSWER")
    ;


    private final String value;
    EventActionEnum(String value){
        this.value = value;
    }
}
