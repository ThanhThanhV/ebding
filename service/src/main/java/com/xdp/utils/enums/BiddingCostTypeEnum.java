package com.xdp.utils.enums;

import lombok.Getter;

@Getter
public enum BiddingCostTypeEnum {
    LOGISTIC_COST("LOGISTIC_COST"), // phí logistic
    CONTINGENCY_COST("CONTINGENCY_COST"), // phí dự phòng
    ESTIMATION_COST("ESTIMATION_COST"); // phí dự toán

    private final String value;

    BiddingCostTypeEnum(String value) {
        this.value = value;
    }
}
