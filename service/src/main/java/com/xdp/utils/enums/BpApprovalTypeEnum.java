package com.xdp.utils.enums;

import lombok.Getter;

@Getter
public enum BpApprovalTypeEnum {
//    phe duyet bao cao ho so de xuat ky thuat
    TECHNICAL_APPROVAL("TECHNICAL_APPROVAL"),
//    phe duyet bao cao ket qua lua chon nha thau
    VENDOR_SELECTION_PLAN_APPROVAL("VENDOR_SELECTION_PLAN_APPROVAL");

    private final String value;

    BpApprovalTypeEnum(String value){
        this.value = value;
    }
}
