package com.xdp.utils.enums;

import lombok.Getter;

@Getter
public enum PrCostEstimateEnum {
    PENDING("PENDING"),
    CREATING("CREATING"),
    CREATED("CREATED"),
    ESTIMATING("ESTIMATING"),
    ESTIMATED_REWORK("ESTIMATED_REWORK"),
    ESTIMATED_VALID("ESTIMATED_VALID"),
    CANCEL("CANCEL"),
    NO_NEED("NO_NEED");

    private final String value;

    PrCostEstimateEnum(String value){
        this.value = value;
    }
}
