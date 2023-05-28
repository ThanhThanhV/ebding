package com.xdp.utils.enums;

import lombok.Getter;

@Getter
public enum QuotationTypeEnum {
//    du lieu cu truoc day COMMON
//    bao gia tren web portal PORTAL
//    bao gia tren ho so nha thau VENDOR_DOC
//    chao lai gia RE_OFFER
//    cap nhat gia tai bien ban dam phan NEGOTIATION_PROTOCOL
//    cap nhap gia tai man hieu chinh bao gia ADJUST
    COMMON("COMMON"),
    PORTAL("PORTAL"),
    VENDOR_DOC("VENDOR_DOC"),
    RE_OFFER("RE_OFFER"),
    NEGOTIATION_PROTOCOL("NEGOTIATION_PROTOCOL"),
    ADJUST("ADJUST");

    private final String value;

    QuotationTypeEnum(String value) {
        this.value = value;
    }
}
