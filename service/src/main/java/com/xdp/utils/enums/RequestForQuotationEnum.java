package com.xdp.utils.enums;

import lombok.Getter;

@Getter
public enum RequestForQuotationEnum {
    NEW("NEW"),
    SENT_RFQ("SENT_RFQ"),
    RECEIVED_RFQ("RECEIVED_RFQ"),
    SENT_QUOTE("SENT_QUOTE"),
    RECEIVED_QUOTE("RECEIVED_QUOTE"),
    SENT_QUOTE_LATE("SENT_QUOTE_LATE"),
    REJECT("REJECT"),
    SENT_QUOTE_VALID("SENT_QUOTE_VALID"),
    SENT_QUOTE_INVALID("SENT_QUOTE_INVALID"),
    SENT_QUOTE_TO_SAP("SENT_QUOTE_TO_SAP");
    private final String value;

    RequestForQuotationEnum(String value) {
        this.value = value;
    }
}
