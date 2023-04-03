package com.xdp.utils.enums;

import lombok.Getter;

@Getter
public enum HsCategoryEnum {
    // danh sach cac tab cua man xu ly tinh huong
    EVALUATION_VALIDITY("EVALUATION_VALIDITY"),
    EVALUATION_CAPACITY("EVALUATION_CAPACITY"),
    TECHNICAL_REVIEW("TECHNICAL_REVIEW"),
    COMPARE_OFFER("COMPARE_OFFER"),
    PROPOSE("PROPOSE");

    private final String value;

    HsCategoryEnum(String value) {
        this.value = value;
    }
}
