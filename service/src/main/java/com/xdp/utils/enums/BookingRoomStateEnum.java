package com.xdp.utils.enums;

import lombok.Getter;

@Getter
public enum BookingRoomStateEnum {
    DRAFT("DRAFT"),
    SENT("SENT"),
    BOOKED("BOOKED"),
    FAILED("FAILED");

    private final String value;
    BookingRoomStateEnum(String value){
        this.value = value;
    }
}
