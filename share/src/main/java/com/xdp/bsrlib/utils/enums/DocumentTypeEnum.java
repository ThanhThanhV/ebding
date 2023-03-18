package com.xdp.bsrlib.utils.enums;

import lombok.Getter;

import java.util.HashMap;
import java.util.stream.Stream;

@Getter
public enum DocumentTypeEnum {
    DOC_TYPE_STATEMENT("doc_type_statement"),
    DOC_TYPE_DECIDE("doc_type_decide"),
    DOC_TYPE_REPORT("doc_type_report"),
    DOC_TYPE_NOTE("doc_type_note"),
    DOC_TYPE_NOTIFICATION("doc_type_notification"),
    DOC_TYPE_DOCUMENTARY("doc_type_documentary"),
    DOC_TYPE_BRIEF_TENDER_OFFER("doc_type_brief_tender_offer"),
    DOC_TYPE_REQUEST_DOCUMENTARY("doc_type_request_documentary"),
    DOC_TYPE_ATTEND_BIDDING_DOCUMENTARY("doc_type_attend_bidding_documentary"),
    DOC_TYPE_TECHNICAL_ATTEND_BIDDING_DOCUMENTARY("doc_type_technical_attend_bidding_documentary"),
    DOC_TYPE_FINANCIAL_ATTEND_BIDDING_DOCUMENTARY("doc_type_financial_attend_bidding_documentary"),
    DOC_TYPE_ADDITIONAL_ATTEND_BIDDING_DOCUMENTARY("doc_type_additional_attend_bidding_documentary"),
    DOC_TYPE_PAYMENT_ORDER_NOTE("doc_type_payment_order_note"),
    DOC_TYPE_LETTER_OF_INTRODUCTION("doc_type_letter_of_introduction");

    private final String value;

    DocumentTypeEnum(String value){
        this.value = value;
    }

    public static Stream<DocumentTypeEnum> stream() {
        return Stream.of(DocumentTypeEnum.values());
    }

    public static HashMap<String, String> getList() {
        HashMap<String, String> res = new HashMap<>();
        for(DocumentTypeEnum s : values()){
            res.put(s.name(), s.getValue());
        }
        return res;
    }
}
