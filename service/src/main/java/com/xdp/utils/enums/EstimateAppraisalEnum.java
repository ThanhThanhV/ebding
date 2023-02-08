package com.xdp.utils.enums;

import lombok.Getter;

@Getter
public enum EstimateAppraisalEnum {
    NEW("NEW"),
    PENDING("PENDING"),
    APPROVED("APPROVED"),
    REJECTED("REJECTED"),
    CANCELED("CANCELED"),
    RECALL("RECALL"),
    REWORK("REWORK");

    private final String value;

    EstimateAppraisalEnum(String value) {
        this.value = value;
    }
}
