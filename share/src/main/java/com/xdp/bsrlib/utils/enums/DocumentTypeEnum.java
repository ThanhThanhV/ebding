package com.xdp.bsrlib.utils.enums;

import lombok.Getter;

import java.util.HashMap;
import java.util.stream.Stream;

@Getter
public enum DocumentTypeEnum {
    DOC_TYPE_STATEMENT("doc_type_statement"),
    DOC_TYPE_BRIEF_TENDER_OFFER("doc_type_brief_tender_offer");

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
