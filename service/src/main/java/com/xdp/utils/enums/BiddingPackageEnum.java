package com.xdp.utils.enums;

import lombok.Getter;

@Getter
public enum BiddingPackageEnum {
    NEW("NEW"),
    TRANSFERRING_ASSIGNMENT("TRANSFERRING_ASSIGNMENT"),
    TRANSFERRED_ASSIGNMENT("TRANSFERRED_ASSIGNMENT"),
    VENDOR_SELECTION_PLAN("VENDOR_SELECTION_PLAN"),
    OPEN_BIDDING("OPEN_BIDDING"),
    CLOSE_BIDDING("CLOSE_BIDDING"),
    OPEN_DOCUMENT("OPEN_DOCUMENT"),
    CANCEL("CANCEL"),
    EXTEND("EXTEND"),
    VENDOR_SELECTION("VENDOR_SELECTION"),
    VENDOR_SELECTION_COMPLETE("VENDOR_SELECTION_COMPLETE");

    private final String value;
    BiddingPackageEnum(String value){
        this.value = value;
    }
}
