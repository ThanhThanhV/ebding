package com.xdp.utils.enums;

import lombok.Getter;

@Getter
public enum PurchaseRequisitionDocumentEnum {
    CERTIFICATE_OF_ORIGIN("CERTIFICATE_OF_ORIGIN"),
    LETTER_OF_GUARANTEE("LETTER_OF_GUARANTEE"),
    MANUL_CERT_OF_CONFORMANCE("MANUL_CERT_OF_CONFORMANCE"),
    MATERIAL_TEST_CERT("MATERIAL_TEST_CERT"),
    OTHER("OTHER");

    private final String value;

    PurchaseRequisitionDocumentEnum(String value) {
        this.value = value;
    }
}
