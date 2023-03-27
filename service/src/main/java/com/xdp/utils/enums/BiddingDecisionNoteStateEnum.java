package com.xdp.utils.enums;

import lombok.Getter;

@Getter
public enum BiddingDecisionNoteStateEnum {
    NEW("NEW"),
    PENDING("PENDING"),
    APPROVED("APPROVED"),
    REJECTED("REJECTED"),
    RECALL("RECALL"),
    CANCELED("CANCELED");

    private final String value;
    BiddingDecisionNoteStateEnum(String value){
        this.value = value;
    }
}
