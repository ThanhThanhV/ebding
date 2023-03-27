package com.xdp.utils.enums;

import lombok.Getter;

@Getter
public enum BiddingDecisionNoteTypeEnum {
    HARD_CANCEL("HARD_CANCEL"),
    SOFT_CANCEL("SOFT_CANCEL");

    private final String value;
    BiddingDecisionNoteTypeEnum(String value){
        this.value = value;
    }
}
