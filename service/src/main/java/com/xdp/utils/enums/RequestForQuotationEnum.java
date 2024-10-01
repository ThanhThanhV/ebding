package com.xdp.utils.enums;

import lombok.Getter;

@Getter
public enum RequestForQuotationEnum {
    NEW("NEW"),
    SENT_RFQ("SENT_RFQ"),
    NOT_SENT_RFQ("NOT_SENT_RFQ"),
    RECEIVED_QUOTE("RECEIVED_QUOTE"),
    SENT_QUOTE_LATE("SENT_QUOTE_LATE"),
    REJECT("REJECT"),
    SENT_QUOTE_VALID("SENT_QUOTE_VALID"),
    SENT_QUOTE_INVALID("SENT_QUOTE_INVALID"),
    SENT_QUOTE_TO_SAP("SENT_QUOTE_TO_SAP"),
    RECALL("RECALL"), // trả lại cập nhật
    CANCELED("CANCELED"); // từ chối không trình lại
    private final String value;

    RequestForQuotationEnum(String value) {
        this.value = value;
    }
}
