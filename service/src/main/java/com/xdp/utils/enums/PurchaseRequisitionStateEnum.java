package com.xdp.utils.enums;

import lombok.Getter;

@Getter
public enum PurchaseRequisitionStateEnum {
    APPROVED("APPROVED"),
    ESTIMATED("ESTIMATED"),
    PURCHASING("PURCHASING"),
    PURCHASED("PURCHASED"),
    DELETED("DELETED");

    private final String value;

    PurchaseRequisitionStateEnum(String value) {
        this.value = value;
    }
}
