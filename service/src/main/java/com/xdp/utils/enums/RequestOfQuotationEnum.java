package com.xdp.utils.enums;

import lombok.Getter;

@Getter
public enum RequestOfQuotationEnum {
    NEW("NEW"),
    SENT_RFQ("SENT_RFQ"),
    RECEIVED_QUOTE("RECEIVED_QUOTE"),
    SENT_QUOTE_LATE("SENT_QUOTE_LATE"),
    REJECT("REJECT"),
    SENT_QUOTE_VALID("SENT_QUOTE_VALID"),
    SENT_QUOTE_INVALID("SENT_QUOTE_INVALID"),
    SENT_QUOTE_TO_SAP("SENT_QUOTE_TO_SAP");
    private final String value;

    RequestOfQuotationEnum(String value) {
        this.value = value;
    }
}
