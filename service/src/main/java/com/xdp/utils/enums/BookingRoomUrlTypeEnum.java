package com.xdp.utils.enums;

import lombok.Getter;

@Getter
public enum BookingRoomUrlTypeEnum {
    OTHER("OTHER"),
    MS_TEAM("MS_TEAM"),
    CMS("CMS");

    private final String value;
    BookingRoomUrlTypeEnum(String value){
        this.value = value;
    }
}
