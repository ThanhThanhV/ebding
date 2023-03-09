package com.xdp.utils.enums;

import lombok.Getter;

@Getter
public enum DocumentStatusEnum {
    DRAFT("Draft"),
    SIGNING("InProgress"),
    SIGNED("Completed"),
    REJECTED("Rejected"),
    CANCELED("Canceled"),
    REFERENCE("Reference"),
    ATTENDED("Attended"); // khi nhà thầu gửi phê duyệt hồ sơ

    private final String value;
    DocumentStatusEnum(String value){
        this.value = value;
    }
}
